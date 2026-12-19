<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Comment;
use App\Models\Follow;
use App\Models\Like;
use App\Models\Post;
use App\Models\PostMedia;
use App\Models\Share;
use App\Models\Story;
use App\Models\StoryView;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class SocialController extends Controller
{
    public function feed(Request $request): JsonResponse
    {
        $userId = $request->user()->id;
        $posts = Post::with(['user:id,name,account_level', 'user.profile:user_id,avatar_path,is_verified', 'media'])
            ->latest()
            ->paginate(20);

        $likedIds = Like::where('user_id', $userId)
            ->whereIn('post_id', $posts->pluck('id'))
            ->pluck('post_id')
            ->all();

        $posts->getCollection()->transform(function ($post) use ($likedIds) {
            $post->liked_by_me = in_array($post->id, $likedIds, true);
            $post->media->transform(function ($m) {
                $m->url = Storage::disk('public')->url($m->storage_path);
                return $m;
            });
            return $post;
        });

        return response()->json($posts);
    }

    public function createPost(Request $request): JsonResponse
    {
        $data = $request->validate([
            'body' => ['nullable', 'string', 'max:2500'],
            'media.*' => ['nullable', 'file', 'mimes:jpg,jpeg,png,webp,mp4,mov,webm', 'max:25600'],
        ]);

        if (empty(trim((string) ($data['body'] ?? ''))) && !$request->hasFile('media')) {
            return response()->json(['message' => 'Post text or media is required.'], 422);
        }

        $post = DB::transaction(function () use ($request, $data) {
            $files = $request->file('media', []);
            $mediaType = 'NONE';
            if (!empty($files)) {
                $firstMime = $files[0]->getMimeType() ?? '';
                $mediaType = str_starts_with($firstMime, 'video/') ? 'VIDEO' : 'IMAGE';
            }

            $post = Post::create([
                'user_id' => $request->user()->id,
                'body' => $data['body'] ?? '',
                'media_type' => $mediaType,
            ]);

            foreach ($files as $idx => $file) {
                $mime = $file->getMimeType() ?? 'image/jpeg';
                $type = str_starts_with($mime, 'video/') ? 'VIDEO' : 'IMAGE';
                $path = $file->store('social/posts', 'public');
                PostMedia::create([
                    'post_id' => $post->id,
                    'type' => $type,
                    'storage_path' => $path,
                    'mime_type' => $mime,
                    'file_size' => $file->getSize(),
                    'sort_order' => $idx,
                ]);
            }

            return $post->load(['user:id,name,account_level', 'user.profile:user_id,avatar_path,is_verified', 'media']);
        });

        return response()->json(['post' => $post], 201);
    }

    public function deletePost(Request $request, int $id): JsonResponse
    {
        $post = Post::with('media')->findOrFail($id);
        if ($post->user_id !== $request->user()->id && !$request->user()->isAdmin()) {
            return response()->json(['message' => 'Forbidden.'], 403);
        }

        foreach ($post->media as $m) {
            Storage::disk('public')->delete($m->storage_path);
        }
        $post->delete();

        return response()->json(['message' => 'Post deleted.']);
    }

    public function toggleLike(Request $request, int $id): JsonResponse
    {
        $post = Post::findOrFail($id);
        $userId = $request->user()->id;

        $existing = Like::where('post_id', $post->id)->where('user_id', $userId)->first();
        if ($existing) {
            $existing->delete();
            $post->decrement('likes_count');
            return response()->json(['liked' => false, 'likes_count' => max(0, $post->fresh()->likes_count)]);
        }

        Like::create(['post_id' => $post->id, 'user_id' => $userId]);
        $post->increment('likes_count');

        return response()->json(['liked' => true, 'likes_count' => $post->fresh()->likes_count]);
    }

    public function sharePost(Request $request, int $id): JsonResponse
    {
        $post = Post::findOrFail($id);
        Share::create(['post_id' => $post->id, 'user_id' => $request->user()->id]);
        $post->increment('shares_count');

        return response()->json(['shares_count' => $post->fresh()->shares_count]);
    }

    public function comments(int $id): JsonResponse
    {
        $comments = Comment::with(['user:id,name', 'user.profile:user_id,avatar_path', 'replies.user:id,name'])
            ->where('post_id', $id)
            ->whereNull('parent_id')
            ->latest()
            ->get();

        return response()->json(['comments' => $comments]);
    }

    public function addComment(Request $request, int $id): JsonResponse
    {
        $post = Post::findOrFail($id);
        $data = $request->validate([
            'body' => ['required', 'string', 'max:1000'],
            'parent_id' => ['nullable', 'exists:comments,id'],
        ]);

        $comment = Comment::create([
            'post_id' => $post->id,
            'user_id' => $request->user()->id,
            'parent_id' => $data['parent_id'] ?? null,
            'body' => $data['body'],
        ]);
        $post->increment('comments_count');

        return response()->json(['comment' => $comment->load('user:id,name')], 201);
    }

    public function deleteComment(Request $request, int $id): JsonResponse
    {
        $comment = Comment::findOrFail($id);
        if ($comment->user_id !== $request->user()->id && !$request->user()->isAdmin()) {
            return response()->json(['message' => 'Forbidden.'], 403);
        }
        $comment->post?->decrement('comments_count');
        $comment->delete();

        return response()->json(['message' => 'Comment deleted.']);
    }

    public function likeComment(int $id): JsonResponse
    {
        $comment = Comment::findOrFail($id);
        $comment->increment('likes_count');
        return response()->json(['likes_count' => $comment->fresh()->likes_count]);
    }

    public function stories(): JsonResponse
    {
        $stories = Story::with(['user:id,name', 'user.profile:user_id,avatar_path'])
            ->where('expires_at', '>', now())
            ->latest()
            ->get()
            ->map(function ($s) {
                if ($s->storage_path) {
                    $s->media_url = Storage::disk('public')->url($s->storage_path);
                }
                return $s;
            });

        return response()->json(['stories' => $stories]);
    }

    public function createStory(Request $request): JsonResponse
    {
        $data = $request->validate([
            'media_type' => ['required', 'in:TEXT,IMAGE,VIDEO'],
            'caption' => ['nullable', 'string', 'max:300'],
            'bg_hex' => ['nullable', 'regex:/^#[0-9A-Fa-f]{6}$/'],
            'media' => ['nullable', 'file', 'mimes:jpg,jpeg,png,webp,mp4,mov,webm', 'max:25600'],
        ]);

        $path = $request->hasFile('media')
            ? $request->file('media')->store('social/stories', 'public')
            : null;

        $story = Story::create([
            'user_id' => $request->user()->id,
            'media_type' => $data['media_type'],
            'storage_path' => $path,
            'caption' => $data['caption'] ?? '',
            'bg_hex' => $data['bg_hex'] ?? '#1B1D23',
            'expires_at' => now()->addHours(24),
        ]);

        return response()->json(['story' => $story], 201);
    }

    public function viewStory(Request $request, int $id): JsonResponse
    {
        $story = Story::findOrFail($id);
        $view = StoryView::firstOrCreate(['story_id' => $story->id, 'user_id' => $request->user()->id]);
        if ($view->wasRecentlyCreated) {
            $story->increment('views_count');
        }
        return response()->json(['views_count' => $story->fresh()->views_count]);
    }

    public function reactStory(Request $request, int $id): JsonResponse
    {
        $story = Story::findOrFail($id);
        $view = StoryView::firstOrCreate(['story_id' => $story->id, 'user_id' => $request->user()->id]);
        if (!$view->reacted) {
            $view->update(['reacted' => true]);
            $story->increment('reactions_count');
        }
        return response()->json(['reactions_count' => $story->fresh()->reactions_count]);
    }

    public function deleteStory(Request $request, int $id): JsonResponse
    {
        $story = Story::findOrFail($id);
        if ($story->user_id !== $request->user()->id && !$request->user()->isAdmin()) {
            return response()->json(['message' => 'Forbidden.'], 403);
        }
        if ($story->storage_path) {
            Storage::disk('public')->delete($story->storage_path);
        }
        $story->delete();
        return response()->json(['message' => 'Story deleted.']);
    }

    public function members(Request $request): JsonResponse
    {
        $userId = $request->user()->id;
        $followingIds = Follow::where('follower_id', $userId)->pluck('following_id')->all();

        $members = User::with('profile:user_id,avatar_path,bio,followers_count,is_verified')
            ->where('id', '!=', $userId)
            ->where('status', 'ACTIVE')
            ->select('id', 'name', 'account_level', 'created_at')
            ->limit(40)
            ->get()
            ->map(function ($m) use ($followingIds) {
                $m->is_following = in_array($m->id, $followingIds, true);
                return $m;
            });

        return response()->json(['members' => $members]);
    }

    public function toggleFollow(Request $request, int $id): JsonResponse
    {
        $target = User::findOrFail($id);
        if ($target->id === $request->user()->id) {
            return response()->json(['message' => 'You cannot follow yourself.'], 422);
        }

        $existing = Follow::where('follower_id', $request->user()->id)->where('following_id', $target->id)->first();
        if ($existing) {
            $existing->delete();
            $target->profile?->decrement('followers_count');
            $request->user()->profile?->decrement('following_count');
            return response()->json(['following' => false]);
        }

        Follow::create(['follower_id' => $request->user()->id, 'following_id' => $target->id]);
        $target->profile?->increment('followers_count');
        $request->user()->profile?->increment('following_count');
        return response()->json(['following' => true]);
    }
}
