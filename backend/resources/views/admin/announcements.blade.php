@extends('layouts.admin')
@section('header', 'Announcements')
@section('content')
<form method="POST" action="{{ route('admin.announcements.store') }}" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
    @csrf
    <div class="grid md:grid-cols-3 gap-3">
        <input name="title" placeholder="Announcement title" required class="md:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
        <input name="badge" value="UPDATE" placeholder="Badge" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    </div>
    <textarea name="message" rows="3" placeholder="Message body..." required class="w-full rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm"></textarea>
    <button class="px-5 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Publish</button>
</form>
<div class="space-y-3">
    @foreach($announcements as $a)
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-4">
            <span class="text-[11px] font-bold uppercase text-[#FF334F]">{{ $a->badge }}</span>
            <h3 class="font-semibold text-white mt-1">{{ $a->title }}</h3>
            <p class="text-sm text-zinc-400 mt-1">{{ $a->message }}</p>
        </div>
    @endforeach
</div>
@endsection
