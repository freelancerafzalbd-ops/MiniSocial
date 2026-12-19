<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class EarningChannel extends Model
{
    protected $fillable = [
        'slug', 'title', 'description', 'category', 'reward_amount',
        'daily_limit', 'min_level', 'requires_approval', 'enabled',
        'starts_at', 'ends_at', 'sort_order',
    ];
    protected $casts = ['requires_approval' => 'boolean', 'enabled' => 'boolean'];
}
