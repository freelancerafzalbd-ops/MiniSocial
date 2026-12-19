@extends('layouts.admin')
@section('header', 'System Settings')
@section('content')
<form method="POST" action="{{ route('admin.settings.update') }}" class="max-w-2xl bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-4 text-sm">
    @csrf
    <label class="block">Site Name<input name="site_name" value="{{ $settings['site_name'] ?? 'MiniSocial' }}" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Primary Accent Hex<input name="site_theme_primary" value="{{ $settings['site_theme_primary'] ?? '#FF334F' }}" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Referral Commission ($)<input name="referral_commission" type="number" step="0.01" value="{{ $settings['referral_commission'] ?? '0.50' }}" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">App Version<input name="app_version" value="{{ $settings['app_version'] ?? '1.0.0' }}" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Maintenance Mode
        <select name="maintenance_mode" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5">
            <option value="0" {{ ($settings['maintenance_mode'] ?? '0') === '0' ? 'selected' : '' }}>Off (Live)</option>
            <option value="1" {{ ($settings['maintenance_mode'] ?? '0') === '1' ? 'selected' : '' }}>On (Maintenance)</option>
        </select>
    </label>
    <button class="px-6 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold">Save Settings</button>
</form>
@endsection
