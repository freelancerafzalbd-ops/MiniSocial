@extends('layouts.app')
@section('title', 'Support Tickets — MiniSocial')
@section('content')
<div class="max-w-4xl mx-auto px-4 py-10 space-y-6">
    <h1 class="text-2xl font-bold text-white">Support Tickets</h1>
    <form method="POST" action="{{ route('contact.submit') }}" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-4">
        @csrf
        <input name="subject" placeholder="Subject" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
        <textarea name="message" rows="4" placeholder="Describe your question or payout inquiry..." required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white"></textarea>
        <button class="px-5 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Submit Ticket</button>
    </form>
    <div class="space-y-3">
        @forelse($tickets as $t)
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <div class="font-semibold text-white">{{ $t->subject }}</div>
                    <span class="text-xs px-2.5 py-0.5 rounded-full bg-white/10 text-zinc-200">{{ $t->status }}</span>
                </div>
                <p class="text-sm text-zinc-400 mt-2">{{ $t->message }}</p>
                @if($t->admin_reply)
                    <div class="mt-3 p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-sm text-emerald-200">
                        <strong>Admin:</strong> {{ $t->admin_reply }}
                    </div>
                @endif
            </div>
        @empty
            <p class="text-zinc-400 text-sm">No support tickets yet.</p>
        @endforelse
    </div>
</div>
@endsection
