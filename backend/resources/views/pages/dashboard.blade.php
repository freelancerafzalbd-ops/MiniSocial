@extends('layouts.app')
@section('title', 'Dashboard — MiniSocial')
@section('content')
<div class="max-w-7xl mx-auto px-4 py-10 space-y-8">
    <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
            <h1 class="text-2xl font-bold text-white">Welcome back, {{ $user->name }}</h1>
            <p class="text-sm text-zinc-400">Referral code: <span class="text-[#FF334F] font-mono font-semibold">{{ $user->referral_code }}</span> · Level {{ $user->account_level }}</p>
        </div>
        <div class="flex items-center gap-3">
            <a href="{{ route('wallet') }}" class="px-4 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Wallet</a>
            <form method="POST" action="{{ route('logout') }}">@csrf<button class="px-4 py-2 rounded-xl bg-[#1B1D23] border border-white/10 text-sm">Sign Out</button></form>
        </div>
    </div>

    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Available Balance</div>
            <div class="text-2xl font-bold text-white mt-2">${{ number_format($user->wallet?->available_balance ?? 0, 2) }}</div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Today's Earnings</div>
            <div class="text-2xl font-bold text-emerald-400 mt-2">${{ number_format($user->wallet?->today_earnings ?? 0, 2) }}</div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Lifetime Earnings</div>
            <div class="text-2xl font-bold text-white mt-2">${{ number_format($user->wallet?->total_earnings ?? 0, 2) }}</div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Referrals</div>
            <div class="text-2xl font-bold text-[#FF334F] mt-2">{{ $referralCount }}</div>
        </div>
    </div>

    <div class="grid lg:grid-cols-2 gap-6">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white mb-4">Recent Ledger Transactions</h2>
            <div class="space-y-3 text-sm">
                @forelse($transactions as $tx)
                    <div class="flex items-center justify-between py-2 border-b border-white/5">
                        <div>
                            <div class="font-medium text-white">{{ $tx->title }}</div>
                            <div class="text-xs text-zinc-400">{{ $tx->created_at->diffForHumans() }} · {{ $tx->status }}</div>
                        </div>
                        <span class="font-semibold {{ $tx->direction === 'CREDIT' ? 'text-emerald-400' : 'text-[#FF334F]' }}">
                            {{ $tx->direction === 'CREDIT' ? '+' : '-' }}${{ number_format($tx->amount, 2) }}
                        </span>
                    </div>
                @empty
                    <p class="text-zinc-400">No transactions yet. Start earning from any of the 15 channels.</p>
                @endforelse
            </div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white mb-4">Quick Earning Shortcuts</h2>
            <div class="grid sm:grid-cols-2 gap-3">
                @foreach($channels as $ch)
                    <a href="{{ route('earn-hub') }}" class="rounded-xl bg-[#101114] border border-white/5 p-3.5 hover:border-[#FF334F]/50 transition">
                        <div class="font-semibold text-white text-sm">{{ $ch->title }}</div>
                        <div class="text-xs text-emerald-400 mt-1">${{ number_format($ch->reward_amount, 2) }} / task</div>
                    </a>
                @endforeach
            </div>
        </div>
    </div>
</div>
@endsection
