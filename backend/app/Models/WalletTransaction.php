<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class WalletTransaction extends Model
{
    protected $fillable = [
        'user_id', 'idempotency_key', 'type', 'direction', 'amount',
        'balance_after', 'status', 'title', 'channel_slug', 'reference_id',
    ];
    public function user() { return $this->belongsTo(User::class); }
}
