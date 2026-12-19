<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Wallet extends Model
{
    protected $fillable = ['user_id', 'available_balance', 'pending_balance', 'total_earnings', 'today_earnings', 'total_withdrawn'];
    protected $casts = [
        'available_balance' => 'decimal:4',
        'pending_balance' => 'decimal:4',
        'total_earnings' => 'decimal:4',
        'today_earnings' => 'decimal:4',
        'total_withdrawn' => 'decimal:4',
    ];
    public function user() { return $this->belongsTo(User::class); }
}
