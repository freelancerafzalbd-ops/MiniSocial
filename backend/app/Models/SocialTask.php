<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class SocialTask extends Model
{
    protected $fillable = [
        'platform', 'title', 'instructions', 'action_url', 'reward_amount', 'daily_limit', 'enabled',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
        'enabled' => 'boolean',
    ];
}
