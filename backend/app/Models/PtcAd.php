<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class PtcAd extends Model
{
    protected $fillable = [
        'advertiser_id', 'title', 'advertiser_name', 'description', 'target_url',
        'duration_seconds', 'reward_amount', 'daily_limit', 'impressions', 'clicks', 'status',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
    ];

    public function advertiser() { return $this->belongsTo(User::class, 'advertiser_id'); }
    public function views() { return $this->hasMany(PtcView::class); }
}
