<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ShortLinkCompletion extends Model
{
    protected $fillable = ['short_link_id', 'user_id', 'completion_date', 'ip_hash'];

    protected $casts = ['completion_date' => 'date'];

    public function shortLink() { return $this->belongsTo(ShortLink::class); }
    public function user() { return $this->belongsTo(User::class); }
}
