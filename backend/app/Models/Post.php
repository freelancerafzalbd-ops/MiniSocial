<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Post extends Model
{
    protected $fillable = ['user_id', 'body', 'media_type', 'likes_count', 'comments_count', 'shares_count'];
    public function user() { return $this->belongsTo(User::class); }
    public function media() { return $this->hasMany(PostMedia::class)->orderBy('sort_order'); }
    public function comments() { return $this->hasMany(Comment::class); }
    public function likes() { return $this->hasMany(Like::class); }
}
