<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class SurveySubmission extends Model
{
    protected $fillable = ['survey_id', 'user_id', 'answers', 'reward_amount', 'status'];

    protected $casts = [
        'answers' => 'array',
        'reward_amount' => 'decimal:4',
    ];

    public function survey() { return $this->belongsTo(Survey::class); }
    public function user() { return $this->belongsTo(User::class); }
}
