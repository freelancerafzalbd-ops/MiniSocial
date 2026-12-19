<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Survey extends Model
{
    protected $fillable = [
        'title', 'topic', 'estimated_minutes', 'min_level', 'reward_amount', 'questions', 'enabled',
    ];

    protected $casts = [
        'reward_amount' => 'decimal:4',
        'questions' => 'array',
        'enabled' => 'boolean',
    ];

    public function submissions() { return $this->hasMany(SurveySubmission::class); }
}
