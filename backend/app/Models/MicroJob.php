<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class MicroJob extends Model
{
    protected $fillable = [
        'title', 'category', 'description', 'instructions',
        'reward_amount', 'daily_limit', 'remaining_slots', 'enabled',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
        'enabled' => 'boolean',
    ];

    public function submissions() { return $this->hasMany(JobSubmission::class); }
}
