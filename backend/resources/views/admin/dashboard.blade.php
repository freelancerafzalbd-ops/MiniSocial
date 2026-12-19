@extends('layouts.admin')
@section('header', 'Executive Dashboard')
@section('content')
<div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
    @foreach([
        ['label' => 'Total Users', 'val' => number_format($stats['total_users']), 'cls' => 'text-white'],
        ['label' => 'Active Users', 'val' => number_format($stats['active_users']), 'cls' => 'text-emerald-400'],
        ['label' => 'Banned / Suspended', 'val' => number_format($stats['banned_users']), 'cls' => 'text-red-400'],
        ['label' => 'Today Registrations', 'val' => number_format($stats['today_registrations']), 'cls' => 'text-white'],
        ['label' => 'Approved Deposits', 'val' => '$' . number_format($stats['total_deposits'], 2), 'cls' => 'text-emerald-400'],
        ['label' => 'Approved Withdrawals', 'val' => '$' . number_format($stats['total_withdrawals'], 2), 'cls' => 'text-[#FF334F]'],
        ['label' => 'Pending Withdrawals', 'val' => number_format($stats['pending_withdrawals']), 'cls' => 'text-amber-400'],
        ['label' => 'Pending Submissions', 'val' => number_format($stats['pending_submissions']), 'cls' => 'text-amber-400'],
        ['label' => 'Total User Earnings', 'val' => '$' . number_format($stats['total_user_earnings'], 2), 'cls' => 'text-white'],
        ['label' => 'Today Transactions', 'val' => number_format($stats['today_transactions']), 'cls' => 'text-white'],
        ['label' => 'Pending Deposits', 'val' => number_format($stats['pending_deposits']), 'cls' => 'text-amber-400'],
        ['label' => 'Open Support Tickets', 'val' => number_format($stats['open_tickets']), 'cls' => 'text-[#FF334F]'],
    ] as $kpi)
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-4">
            <div class="text-xs text-zinc-400 uppercase tracking-wider">{{ $kpi['label'] }}</div>
            <div class="text-2xl font-bold mt-2 {{ $kpi['cls'] }}">{{ $kpi['val'] }}</div>
        </div>
    @endforeach
</div>

<div class="grid lg:grid-cols-2 gap-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
        <h2 class="font-bold text-white mb-4">Recent Members</h2>
        <div class="space-y-3 text-sm">
            @forelse($recentUsers as $u)
                <div class="flex items-center justify-between py-2 border-b border-white/5">
                    <div>
                        <div class="font-medium text-white">{{ $u->name }}</div>
                        <div class="text-xs text-zinc-400">{{ $u->email }} · {{ $u->status }}</div>
                    </div>
                    <div class="text-emerald-400 font-semibold">${{ number_format($u->wallet?->available_balance ?? 0, 2) }}</div>
                </div>
            @empty
                <p class="text-zinc-400">No members yet.</p>
            @endforelse
        </div>
    </div>
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
        <h2 class="font-bold text-white mb-4">Recent Audit Logs</h2>
        <div class="space-y-3 text-sm">
            @forelse($recentLogs as $log)
                <div class="py-2 border-b border-white/5">
                    <div class="flex justify-between">
                        <span class="font-mono text-xs text-[#FF334F]">{{ $log->action }}</span>
                        <span class="text-xs text-zinc-500">{{ $log->created_at->diffForHumans() }}</span>
                    </div>
                    <div class="text-zinc-300 text-xs mt-1">{{ $log->detail }}</div>
                </div>
            @empty
                <p class="text-zinc-400">No audit records yet.</p>
            @endforelse
        </div>
    </div>
</div>
@endsection
