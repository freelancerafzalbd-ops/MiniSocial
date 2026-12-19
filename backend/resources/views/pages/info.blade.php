@extends('layouts.app')
@section('title', $page['title'] . ' — MiniSocial')
@section('content')
<div class="max-w-4xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">{{ $page['title'] }}</h1>
    <p class="text-zinc-400 mt-2 text-lg">{{ $page['subtitle'] }}</p>
    <div class="mt-8 space-y-5">
        @foreach($page['sections'] as $section)
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
                <h2 class="text-lg font-bold text-white">{{ $section['heading'] }}</h2>
                <p class="text-zinc-300 mt-2 leading-relaxed">{{ $section['body'] }}</p>
            </div>
        @endforeach
    </div>
</div>
@endsection
