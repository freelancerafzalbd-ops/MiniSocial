<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ShortLink extends Model
{
    protected $fillable = [
        'title', 'publisher', 'destination_url', 'reward_amount', 'daily_limit', 'enabled',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
        'enabled' => 'boolean',
    ];

    public function completions() { return $this->hasMany(ShortLinkCompletion::class); }
}
