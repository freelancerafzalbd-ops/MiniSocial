<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Facades\Storage;

class Story extends Model
{
    protected $fillable = ['user_id', 'media_type', 'storage_path', 'caption', 'bg_hex', 'views_count', 'reactions_count', 'expires_at'];
    protected $casts = ['expires_at' => 'datetime'];
    protected $appends = ['media_url'];

    public function getMediaUrlAttribute(): ?string
    {
        return $this->storage_path ? Storage::disk('public')->url($this->storage_path) : null;
    }

    public function user() { return $this->belongsTo(User::class); }
}
