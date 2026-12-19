@extends('layouts.admin')
@section('header', 'Users & Balance Adjustments')
@section('content')
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl overflow-x-auto">
    <table class="w-full text-sm text-left">
        <thead class="text-xs uppercase text-zinc-400 border-b border-white/10">
            <tr><th class="p-4">User</th><th class="p-4">Role</th><th class="p-4">Status</th><th class="p-4">Balance</th><th class="p-4">Actions</th></tr>
        </thead>
        <tbody class="divide-y divide-white/5">
            @foreach($users as $u)
                <tr>
                    <td class="p-4"><div class="font-medium text-white">{{ $u->name }}</div><div class="text-xs text-zinc-400">{{ $u->email }}</div></td>
                    <td class="p-4 text-xs">{{ $u->role }}</td>
                    <td class="p-4">
                        <form method="POST" action="{{ route('admin.users.status', $u->id) }}" class="flex gap-2">
                            @csrf
                            <select name="status" class="rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                                @foreach(['ACTIVE', 'SUSPENDED', 'BANNED'] as $st)
                                    <option value="{{ $st }}" {{ $u->status === $st ? 'selected' : '' }}>{{ $st }}</option>
                                @endforeach
                            </select>
                            <button class="px-2.5 py-1 rounded-lg bg-white/10 hover:bg-white/20 text-xs">Set</button>
                        </form>
                    </td>
                    <td class="p-4 font-semibold text-emerald-400">${{ number_format($u->wallet?->available_balance ?? 0, 2) }}</td>
                    <td class="p-4">
                        <form method="POST" action="{{ route('admin.users.balance', $u->id) }}" class="flex flex-wrap gap-1.5">
                            @csrf
                            <select name="direction" class="rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                                <option value="CREDIT">Credit</option>
                                <option value="DEBIT">Debit</option>
                            </select>
                            <input name="amount" type="number" step="0.01" min="0.01" placeholder="Amt" required class="w-20 rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                            <input name="reason" placeholder="Audit reason" required class="w-32 rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                            <button class="px-2.5 py-1 rounded-lg bg-[#FF334F] text-white text-xs font-semibold">Apply</button>
                        </form>
                    </td>
                </tr>
            @endforeach
        </tbody>
    </table>
</div>
<div>{{ $users->links() }}</div>
@endsection
