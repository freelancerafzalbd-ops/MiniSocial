@extends('layouts.admin')
@section('header', 'Short Links')
@section('content')
<form method="POST" action="{{ route('admin.short-links.store') }}" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-3 gap-3">
    @csrf
    <input name="title" placeholder="Title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="publisher" placeholder="Provider / Publisher" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="destination_url" type="url" placeholder="https://..." required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.005" value="0.08" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="daily_limit" type="number" value="5" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <button class="rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Add Short Link</button>
</form>
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-2 text-sm">
    @foreach($links as $l)
        <div class="flex justify-between py-2 border-b border-white/5">
            <span class="text-white font-medium">{{ $l->title }} <span class="text-zinc-400">({{ $l->publisher }})</span></span>
            <span class="text-emerald-400 font-semibold">${{ number_format($l->reward_amount, 3) }}</span>
        </div>
    @endforeach
</div>
@endsection
