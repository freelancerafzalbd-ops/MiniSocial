@extends('layouts.admin')
@section('header', 'Payment Methods')
@section('content')
<div class="grid md:grid-cols-2 gap-4">
    @foreach($methods as $m)
        <form method="POST" action="{{ route('admin.payments.update', $m->id) }}" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3 text-xs">
            @csrf
            <div class="flex items-center justify-between">
                <span class="text-base font-bold text-white">{{ $m->name }}</span>
                <label class="flex items-center gap-1.5"><input type="checkbox" name="enabled" value="1" {{ $m->enabled ? 'checked' : '' }}> Enabled</label>
            </div>
            <div class="grid grid-cols-2 gap-2">
                <label>Min Deposit<input name="min_deposit" type="number" step="0.01" value="{{ $m->min_deposit }}" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Max Deposit<input name="max_deposit" type="number" step="0.01" value="{{ $m->max_deposit }}" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Min Withdraw<input name="min_withdraw" type="number" step="0.01" value="{{ $m->min_withdraw }}" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Max Withdraw<input name="max_withdraw" type="number" step="0.01" value="{{ $m->max_withdraw }}" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
            </div>
            <textarea name="instructions" rows="2" class="w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5">{{ $m->instructions }}</textarea>
            <button class="px-4 py-2 rounded-lg bg-[#FF334F] text-white font-semibold">Save {{ $m->name }}</button>
        </form>
    @endforeach
</div>
@endsection
