@extends('layouts.app')
@section('title', 'Social Feed — MiniSocial')
@section('content')
<div class="max-w-3xl mx-auto px-4 py-10 space-y-6">
    <h1 class="text-2xl font-bold text-white">Community Feed & 24h Stories</h1>
    <div class="flex gap-3 overflow-x-auto pb-2">
        @forelse($stories as $story)
            <div class="shrink-0 w-28 h-40 rounded-2xl border border-white/10 p-3 flex flex-col justify-end" style="background: {{ $story->bg_hex }}">
                <div class="text-xs font-semibold text-white truncate">{{ $story->user?->name }}</div>
                <div class="text-[11px] text-zinc-300 truncate">{{ $story->caption }}</div>
            </div>
        @empty
            <div class="text-sm text-zinc-400">No active 24h stories right now.</div>
        @endforelse
    </div>

    <div class="space-y-4">
        @forelse($posts as $post)
            <article class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <div class="font-semibold text-white">{{ $post->user?->name }}</div>
                    <div class="text-xs text-zinc-400">{{ $post->created_at->diffForHumans() }}</div>
                </div>
                <p class="text-zinc-200 mt-3 whitespace-pre-line">{{ $post->body }}</p>
                <div class="mt-4 pt-3 border-t border-white/5 flex gap-6 text-xs text-zinc-400">
                    <span>{{ $post->likes_count }} Likes</span>
                    <span>{{ $post->comments_count }} Comments</span>
                    <span>{{ $post->shares_count }} Shares</span>
                </div>
            </article>
        @empty
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-8 text-center text-zinc-400">No posts published yet.</div>
        @endforelse
    </div>
</div>
@endsection
