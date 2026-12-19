@extends('layouts.admin')
@section('header', 'Social Feed & Story Moderation')
@section('content')
<div class="grid lg:grid-cols-2 gap-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Posts</h2>
        @forelse($posts as $post)
            <div class="py-3 border-b border-white/5 flex justify-between gap-3">
                <div class="min-w-0">
                    <div class="text-xs font-semibold text-[#FF334F]">{{ $post->user?->name }}</div>
                    <p class="text-sm text-zinc-200 truncate">{{ $post->body }}</p>
                </div>
                <form method="POST" action="{{ route('admin.posts.delete', $post->id) }}">@csrf @method('DELETE')<button class="text-xs text-red-400">Delete</button></form>
            </div>
        @empty
            <p class="text-sm text-zinc-400">No posts.</p>
        @endforelse
    </div>
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Stories</h2>
        @forelse($stories as $story)
            <div class="py-3 border-b border-white/5 flex justify-between gap-3">
                <div class="min-w-0">
                    <div class="text-xs font-semibold text-white">{{ $story->user?->name }} · {{ $story->media_type }}</div>
                    <p class="text-sm text-zinc-400 truncate">{{ $story->caption }}</p>
                </div>
                <form method="POST" action="{{ route('admin.stories.delete', $story->id) }}">@csrf @method('DELETE')<button class="text-xs text-red-400">Remove</button></form>
            </div>
        @empty
            <p class="text-sm text-zinc-400">No active stories.</p>
        @endforelse
    </div>
</div>
@endsection
