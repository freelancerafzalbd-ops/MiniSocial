<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Announcement extends Model
{
    protected $fillable = ['title', 'message', 'badge', 'active'];

    protected $casts = ['active' => 'boolean'];
}
