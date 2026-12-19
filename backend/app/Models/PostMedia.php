<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Facades\Storage;

class PostMedia extends Model
{
    protected $table = 'post_media';
    protected $fillable = ['post_id', 'type', 'storage_path', 'mime_type', 'file_size', 'sort_order'];
    protected $appends = ['url'];

    public function getUrlAttribute(): string
    {
        return Storage::disk('public')->url($this->storage_path);
    }

    public function post() { return $this->belongsTo(Post::class); }
}
