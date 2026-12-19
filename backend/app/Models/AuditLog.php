<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class AuditLog extends Model
{
    protected $fillable = ['actor_id', 'action', 'detail', 'ip_address'];

    public function actor() { return $this->belongsTo(User::class, 'actor_id'); }

    public static function record(?int $actorId, string $action, ?string $detail = null): void
    {
        static::create([
            'actor_id' => $actorId,
            'action' => $action,
            'detail' => $detail,
            'ip_address' => request()?->ip(),
        ]);
    }
}
