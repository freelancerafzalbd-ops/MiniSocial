<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class PaymentMethod extends Model
{
    protected $fillable = [
        'slug', 'name', 'network_label', 'min_deposit', 'max_deposit',
        'min_withdraw', 'max_withdraw', 'account_hint', 'instructions', 'enabled',
    ];

    protected $casts = [
        'min_deposit' => 'decimal:2',
        'max_deposit' => 'decimal:2',
        'min_withdraw' => 'decimal:2',
        'max_withdraw' => 'decimal:2',
        'enabled' => 'boolean',
    ];
}
