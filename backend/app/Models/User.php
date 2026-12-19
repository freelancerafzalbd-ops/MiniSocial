<?php

namespace App\Models;

use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable
{
    use HasApiTokens, Notifiable;

    protected $fillable = [
        'name', 'email', 'password', 'google_id', 'referral_code',
        'referred_by', 'account_level', 'role', 'status',
        'check_in_streak', 'last_check_in_date',
    ];

    protected $hidden = ['password', 'remember_token'];

    protected $casts = [
        'email_verified_at' => 'datetime',
        'last_check_in_date' => 'date',
        'password' => 'hashed',
    ];

    public function isAdmin(): bool
    {
        return in_array($this->role, ['ADMIN', 'SUPER_ADMIN'], true);
    }

    public function profile() { return $this->hasOne(UserProfile::class); }
    public function wallet() { return $this->hasOne(Wallet::class); }
    public function transactions() { return $this->hasMany(WalletTransaction::class); }
    public function posts() { return $this->hasMany(Post::class); }
    public function stories() { return $this->hasMany(Story::class); }
    public function deposits() { return $this->hasMany(Deposit::class); }
    public function withdrawals() { return $this->hasMany(Withdrawal::class); }
    public function referrals() { return $this->hasMany(Referral::class, 'referrer_id'); }
}
