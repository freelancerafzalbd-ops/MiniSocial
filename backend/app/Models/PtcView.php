<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class PtcView extends Model
{
    protected $fillable = [
        'ptc_ad_id', 'user_id', 'verification_token', 'view_date',
        'started_at', 'completed_at', 'rewarded',
    ];

    protected $casts = [
        'view_date' => 'date',
        'started_at' => 'datetime',
        'completed_at' => 'datetime',
        'rewarded' => 'boolean',
    ];

    public function ad() { return $this->belongsTo(PtcAd::class, 'ptc_ad_id'); }
    public function user() { return $this->belongsTo(User::class); }
}
