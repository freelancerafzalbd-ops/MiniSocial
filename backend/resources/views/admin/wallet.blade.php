@extends('layouts.admin')
@section('header', 'Deposits & Withdrawals Queue')
@section('content')
<div class="space-y-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Deposits</h2>
        @forelse($deposits as $d)
            <div class="py-3 border-b border-white/5 flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                    <div class="text-white font-medium">{{ $d->user?->name }} · ${{ number_format($d->amount, 2) }} via {{ $d->paymentMethod?->name }}</div>
                    <div class="text-xs text-zinc-400">Ref: {{ $d->tx_reference }} · Sender: {{ $d->sender_account }} · {{ $d->status }}</div>
                </div>
                @if($d->status === 'PENDING')
                    <form method="POST" action="{{ route('admin.deposits.review', $d->id) }}" class="flex gap-2">
                        @csrf
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject</button>
                    </form>
                @endif
            </div>
        @empty
            <p class="text-sm text-zinc-400">No deposits found.</p>
        @endforelse
    </div>

    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Withdrawals</h2>
        @forelse($withdrawals as $w)
            <div class="py-3 border-b border-white/5 flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                    <div class="text-white font-medium">{{ $w->user?->name }} · ${{ number_format($w->amount, 2) }} via {{ $w->paymentMethod?->name }}</div>
                    <div class="text-xs text-zinc-400">To: {{ $w->destination_account }} · {{ $w->status }}</div>
                </div>
                @if($w->status === 'PENDING')
                    <form method="POST" action="{{ route('admin.withdrawals.review', $w->id) }}" class="flex gap-2">
                        @csrf
                        <input name="payout_tx_reference" placeholder="Payout TrxID" class="w-32 rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject & Refund</button>
                    </form>
                @endif
            </div>
        @empty
            <p class="text-sm text-zinc-400">No withdrawals found.</p>
        @endforelse
    </div>
</div>
@endsection
