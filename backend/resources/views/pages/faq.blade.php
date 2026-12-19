@extends('layouts.app')
@section('title', 'FAQ — MiniSocial')
@section('content')
<div class="max-w-4xl mx-auto px-4 py-12 space-y-4">
    <h1 class="text-3xl font-extrabold text-white mb-6">Frequently Asked Questions</h1>
    @foreach([
        ['q' => 'How do PTC timers prevent cheating?', 'a' => 'Every PTC session records a server-side timestamp and unique token. Rewards are only issued when the elapsed server time meets or exceeds the ad duration.'],
        ['q' => 'Which payout methods are supported?', 'a' => 'bKash, Nagad, PayPal, and USDT BEP20, with minimums configurable directly from the Super Admin panel.'],
        ['q' => 'Do the mobile app and website share balances?', 'a' => 'Yes. Both connect to the same Laravel REST API and MySQL ledger database.'],
    ] as $item)
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white">{{ $item['q'] }}</h2>
            <p class="text-sm text-zinc-400 mt-2">{{ $item['a'] }}</p>
        </div>
    @endforeach
</div>
@endsection
