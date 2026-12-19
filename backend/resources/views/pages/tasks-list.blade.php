@extends('layouts.app')
@section('title', $title . ' — MiniSocial')
@section('content')
<div class="max-w-7xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">{{ $title }}</h1>
    <p class="text-zinc-400 mt-2">{{ $subtitle }}</p>
    <div class="grid md:grid-cols-2 lg:grid-cols-3 gap-5 mt-8">
        @forelse($items as $item)
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 flex flex-col justify-between">
                <div>
                    <h2 class="font-bold text-white text-lg">{{ $item->title }}</h2>
                    <p class="text-sm text-zinc-400 mt-1.5">{{ $item->description ?? $item->instructions ?? $item->publisher ?? $item->topic ?? '' }}</p>
                </div>
                <div class="mt-4 pt-3 border-t border-white/5 flex items-center justify-between text-xs">
                    <span class="text-emerald-400 font-bold text-sm">${{ number_format($item->reward_amount, 2) }}</span>
                    <a href="{{ auth()->check() ? route('dashboard') : route('login') }}" class="px-3 py-1.5 rounded-lg bg-[#FF334F] text-white font-semibold">Start</a>
                </div>
            </div>
        @empty
            <div class="col-span-full bg-[#1B1D23] border border-white/10 rounded-2xl p-8 text-center text-zinc-400">
                No active items published yet. Administrators can add new campaigns from <span class="text-white">/admin</span>.
            </div>
        @endforelse
    </div>
</div>
@endsection
