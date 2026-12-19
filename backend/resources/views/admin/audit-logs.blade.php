@extends('layouts.admin')
@section('header', 'Audit Logs')
@section('content')
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl overflow-x-auto">
    <table class="w-full text-sm text-left">
        <thead class="text-xs uppercase text-zinc-400 border-b border-white/10">
            <tr><th class="p-4">Action</th><th class="p-4">Actor</th><th class="p-4">Detail</th><th class="p-4">IP</th><th class="p-4">Time</th></tr>
        </thead>
        <tbody class="divide-y divide-white/5">
            @foreach($logs as $log)
                <tr>
                    <td class="p-4 font-mono text-xs text-[#FF334F]">{{ $log->action }}</td>
                    <td class="p-4 text-zinc-300">{{ $log->actor?->name ?? 'System' }}</td>
                    <td class="p-4 text-zinc-300">{{ $log->detail }}</td>
                    <td class="p-4 text-xs text-zinc-500">{{ $log->ip_address }}</td>
                    <td class="p-4 text-xs text-zinc-500">{{ $log->created_at->diffForHumans() }}</td>
                </tr>
            @endforeach
        </tbody>
    </table>
</div>
<div>{{ $logs->links() }}</div>
@endsection
