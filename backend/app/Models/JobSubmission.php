<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class JobSubmission extends Model
{
    protected $fillable = [
        'micro_job_id', 'user_id', 'proof_text', 'proof_image_path',
        'reward_amount', 'status', 'admin_note',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
    ];

    public function microJob() { return $this->belongsTo(MicroJob::class); }
    public function user() { return $this->belongsTo(User::class); }
}
