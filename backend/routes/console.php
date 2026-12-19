<?php

use Illuminate\Support\Facades\Schedule;
use App\Models\Story;
use Illuminate\Support\Facades\Storage;

Schedule::call(function () {
    $expired = Story::where('expires_at', '<=', now())->get();
    foreach ($expired as $story) {
        if ($story->storage_path) {
            Storage::disk('public')->delete($story->storage_path);
        }
        $story->delete();
    }
})->hourly();
