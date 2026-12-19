@extends('layouts.app')
@section('title', 'Leaderboard — MiniSocial')
@section('content')
<div class="max-w-4xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Top Earners Leaderboard</h1>
    <div class="mt-8 bg-[#1B1D23] border border-white/10 rounded-2xl overflow-hidden">
        <table class="w-full text-sm text-left">
            <thead class="text-xs uppercase text-zinc-400 bg-white/5">
                <tr><th class="px-5 py-3">Rank</th><th class="px-5 py-3">Member</th><th class="px-5 py-3">Level</th><th class="px-5 py-3 text-right">Total Earned</th></tr>
            </thead>
            <tbody class="divide-y divide-white/5">
                @forelse($leaders as $i => $row)
                    <tr>
                        <td class="px-5 py-3 font-bold {{ $i < 3 ? 'text-[#FF334F]' : 'text-zinc-400' }}">#{{ $i + 1 }}</td>
                        <td class="px-5 py-3 text-white font-medium">{{ $row->user?->name }}</td>
                        <td class="px-5 py-3 text-zinc-400">Lv {{ $row->user?->account_level }}</td>
                        <td class="px-5 py-3 text-right text-emerald-400 font-semibold">${{ number_format($row->total_earnings, 2) }}</td>
                    </tr>
                @empty
                    <tr><td colspan="4" class="px-5 py-8 text-center text-zinc-400">Leaderboard updates automatically as members earn.</td></tr>
                @endforelse
            </tbody>
        </table>
    </div>
</div>
@endsection
