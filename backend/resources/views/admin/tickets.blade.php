@extends('layouts.admin')
@section('header', 'Support Tickets')
@section('content')
<div class="space-y-4">
    @forelse($tickets as $t)
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
            <div class="flex justify-between">
                <div>
                    <div class="font-bold text-white">{{ $t->subject }}</div>
                    <div class="text-xs text-zinc-400">{{ $t->user?->name }} ({{ $t->user?->email }}) · {{ $t->status }}</div>
                </div>
            </div>
            <p class="text-sm text-zinc-300">{{ $t->message }}</p>
            <form method="POST" action="{{ route('admin.tickets.reply', $t->id) }}" class="flex flex-wrap gap-2">
                @csrf
                <input name="admin_reply" value="{{ $t->admin_reply }}" placeholder="Write admin reply..." required class="flex-1 min-w-[220px] rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
                <select name="status" class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
                    <option value="ANSWERED">ANSWERED</option>
                    <option value="CLOSED">CLOSED</option>
                </select>
                <button class="px-4 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Send Reply</button>
            </form>
        </div>
    @empty
        <p class="text-zinc-400 text-sm">No support tickets yet.</p>
    @endforelse
</div>
@endsection
