@extends('layouts.app')
@section('title', 'Multi-Income Hub — MiniSocial')
@section('content')
<div class="max-w-7xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Multi-Income Hub</h1>
    <p class="text-zinc-400 mt-2">All 15 configurable earning channels loaded dynamically from the database.</p>
    <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-5 mt-8">
        @foreach($channels as $ch)
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <span class="text-xs font-semibold uppercase text-[#FF334F]">{{ $ch->category }}</span>
                    <span class="text-xs px-2.5 py-0.5 rounded-full {{ $ch->enabled ? 'bg-emerald-500/15 text-emerald-400' : 'bg-zinc-700 text-zinc-300' }}">
                        {{ $ch->enabled ? 'Active' : 'Paused' }}
                    </span>
                </div>
                <h2 class="text-lg font-bold text-white mt-2">{{ $ch->title }}</h2>
                <p class="text-sm text-zinc-400 mt-1">{{ $ch->description }}</p>
                <div class="mt-4 pt-3 border-t border-white/5 flex flex-wrap gap-3 text-xs text-zinc-300">
                    <span class="text-emerald-400 font-semibold">${{ number_format($ch->reward_amount, 2) }}</span>
                    <span>Daily limit: {{ $ch->daily_limit }}</span>
                    <span>Min level: {{ $ch->min_level }}</span>
                    <span>{{ $ch->requires_approval ? 'Admin Review' : 'Instant Credit' }}</span>
                </div>
            </div>
        @endforeach
    </div>
</div>
@endsection
