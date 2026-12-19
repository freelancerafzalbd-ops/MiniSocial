<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class UserProfile extends Model
{
    protected $fillable = ['user_id', 'avatar_path', 'bio', 'phone', 'country', 'followers_count', 'following_count', 'is_verified'];
    protected $casts = ['is_verified' => 'boolean'];
    public function user() { return $this->belongsTo(User::class); }
}
