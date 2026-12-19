@extends('layouts.admin')
@section('header', 'Micro Jobs & Proof Submissions')
@section('content')
<form method="POST" action="{{ route('admin.jobs.store') }}" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-3 gap-3">
    @csrf
    <input name="title" placeholder="Job title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="category" placeholder="Category (e.g. Social)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.01" placeholder="Reward ($)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="daily_limit" type="number" value="5" placeholder="Daily limit" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="remaining_slots" type="number" value="100" placeholder="Slots" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="description" placeholder="Short description" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <textarea name="instructions" placeholder="Step-by-step instructions" required class="md:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm"></textarea>
    <button class="rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Create Micro Job</button>
</form>

<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
    <h2 class="font-bold text-white mb-4">Active Jobs</h2>
    <div class="space-y-2 text-sm">
        @foreach($jobs as $job)
            <div class="flex items-center justify-between py-2 border-b border-white/5">
                <div><strong class="text-white">{{ $job->title }}</strong> <span class="text-zinc-400">· ${{ number_format($job->reward_amount, 2) }} · {{ $job->remaining_slots }} slots</span></div>
                <form method="POST" action="{{ route('admin.jobs.delete', $job->id) }}">@csrf @method('DELETE')<button class="text-xs text-red-400 hover:underline">Delete</button></form>
            </div>
        @endforeach
    </div>
</div>

<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
    <h2 class="font-bold text-white mb-4">Submissions Queue</h2>
    <div class="space-y-3 text-sm">
        @forelse($submissions as $sub)
            <div class="flex flex-wrap items-center justify-between gap-3 py-3 border-b border-white/5">
                <div>
                    <div class="font-semibold text-white">{{ $sub->microJob?->title }} — {{ $sub->user?->name }}</div>
                    <div class="text-xs text-zinc-400">{{ $sub->proof_text }} · Status: {{ $sub->status }} · ${{ number_format($sub->reward_amount, 2) }}</div>
                </div>
                @if($sub->status === 'PENDING')
                    <form method="POST" action="{{ route('admin.submissions.review', $sub->id) }}" class="flex gap-2">
                        @csrf
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve & Credit</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject</button>
                    </form>
                @endif
            </div>
        @empty
            <p class="text-zinc-400">No submissions in queue.</p>
        @endforelse
    </div>
</div>
@endsection
