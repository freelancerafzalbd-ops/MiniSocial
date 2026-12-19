@extends('layouts.app')
@section('title', ucfirst($mode) . ' — MiniSocial')
@section('content')
<div class="max-w-md mx-auto px-4 py-14">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-7">
        <h1 class="text-2xl font-bold text-white">
            {{ $mode === 'login' ? 'Sign In' : ($mode === 'register' ? 'Create Account' : 'Reset Password') }}
        </h1>
        @if($errors->any())
            <div class="mt-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-sm px-3.5 py-2.5">
                {{ $errors->first() }}
            </div>
        @endif

        @if($mode === 'login')
            <form method="POST" action="{{ route('login.submit') }}" class="mt-5 space-y-4">
                @csrf
                <input name="email" type="email" value="{{ old('email') }}" placeholder="Email address" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password" type="password" placeholder="Password" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <button type="submit" class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Sign In</button>
            </form>
            <div class="mt-4 text-center">
                <a href="{{ route('auth.google') }}" class="block w-full py-3 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-sm font-medium">Continue with Google</a>
            </div>
            <p class="mt-5 text-xs text-zinc-400 text-center">No account? <a href="{{ route('register') }}" class="text-[#FF334F] font-semibold">Register</a></p>
        @elseif($mode === 'register')
            <form method="POST" action="{{ route('register.submit') }}" class="mt-5 space-y-4">
                @csrf
                <input name="name" value="{{ old('name') }}" placeholder="Full name" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="email" type="email" value="{{ old('email') }}" placeholder="Email address" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password" type="password" placeholder="Password (min 8 chars)" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password_confirmation" type="password" placeholder="Confirm password" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="referral_code" value="{{ old('referral_code', request('ref')) }}" placeholder="Referral code (optional)" class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <button type="submit" class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Create Account</button>
            </form>
            <p class="mt-5 text-xs text-zinc-400 text-center">Already registered? <a href="{{ route('login') }}" class="text-[#FF334F] font-semibold">Sign In</a></p>
        @else
            <p class="text-sm text-zinc-400 mt-3">Contact platform support or configure SMTP mail in <code class="text-zinc-200">.env</code> to enable password reset emails.</p>
            <a href="{{ route('login') }}" class="mt-5 block text-center py-3 rounded-xl bg-[#FF334F] text-white font-semibold">Back to Sign In</a>
        @endif
    </div>
</div>
@endsection
