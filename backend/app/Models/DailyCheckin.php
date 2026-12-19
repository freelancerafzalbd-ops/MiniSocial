<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class DailyCheckin extends Model
{
    protected $fillable = ['user_id', 'checkin_date', 'day_number', 'reward_amount'];

    protected $casts = [
        'checkin_date' => 'date',
        'reward_amount' => 'decimal:4',
    ];

    public function user() { return $this->belongsTo(User::class); }
}
