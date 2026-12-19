<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\DailyCheckin;
use App\Models\EarningChannel;
use App\Models\JobSubmission;
use App\Models\MicroJob;
use App\Models\PtcAd;
use App\Models\PtcView;
use App\Models\ShortLink;
use App\Models\ShortLinkCompletion;
use App\Models\SocialTask;
use App\Models\Survey;
use App\Models\SurveySubmission;
use App\Models\WalletTransaction;
use App\Services\WalletService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class EarnController extends Controller
{
    public function __construct(private WalletService $walletService) {}

    public function channels(): JsonResponse
    {
        $channels = EarningChannel::orderBy('sort_order')->get();
        return response()->json(['channels' => $channels]);
    }

    public function jobs(): JsonResponse
    {
        return response()->json([
            'jobs' => MicroJob::where('enabled', true)->where('remaining_slots', '>', 0)->latest()->get(),
        ]);
    }

    public function submitJob(Request $request, int $id): JsonResponse
    {
        $job = MicroJob::where('enabled', true)->findOrFail($id);
        $data = $request->validate([
            'proof_text' => ['nullable', 'string', 'max:1500'],
            'proof_image' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:4096'],
        ]);

        if (empty($data['proof_text']) && !$request->hasFile('proof_image')) {
            return response()->json(['message' => 'Please provide proof text or a screenshot.'], 422);
        }

        $todayCount = JobSubmission::where('user_id', $request->user()->id)
            ->where('micro_job_id', $job->id)
            ->whereDate('created_at', now()->toDateString())
            ->count();

        if ($todayCount >= $job->daily_limit) {
            return response()->json(['message' => 'Daily submission limit reached for this job.'], 429);
        }

        $imagePath = $request->hasFile('proof_image')
            ? $request->file('proof_image')->store('job-proofs', 'public')
            : null;

        $submission = JobSubmission::create([
            'micro_job_id' => $job->id,
            'user_id' => $request->user()->id,
            'proof_text' => $data['proof_text'] ?? null,
            'proof_image_path' => $imagePath,
            'reward_amount' => $job->reward_amount,
            'status' => 'PENDING',
        ]);

        return response()->json(['submission' => $submission], 201);
    }

    public function ptcAds(Request $request): JsonResponse
    {
        $today = now()->toDateString();
        $completedIds = PtcView::where('user_id', $request->user()->id)
            ->whereDate('view_date', $today)
            ->where('rewarded', true)
            ->pluck('ptc_ad_id')
            ->all();

        $ads = PtcAd::where('status', 'ACTIVE')->latest()->get()->map(function ($ad) use ($completedIds) {
            $ad->completed_today = in_array($ad->id, $completedIds, true);
            return $ad;
        });

        return response()->json(['ads' => $ads]);
    }

    public function startPtcView(Request $request, int $id): JsonResponse
    {
        $ad = PtcAd::where('status', 'ACTIVE')->findOrFail($id);
        $today = now()->toDateString();

        $existing = PtcView::where('ptc_ad_id', $ad->id)
            ->where('user_id', $request->user()->id)
            ->whereDate('view_date', $today)
            ->first();

        if ($existing && $existing->rewarded) {
            return response()->json(['message' => 'Advertisement already rewarded today.'], 409);
        }

        if ($existing) {
            return response()->json([
                'verification_token' => $existing->verification_token,
                'duration_seconds' => $ad->duration_seconds,
                'started_at' => $existing->started_at,
            ]);
        }

        $view = PtcView::create([
            'ptc_ad_id' => $ad->id,
            'user_id' => $request->user()->id,
            'verification_token' => Str::random(48),
            'view_date' => $today,
            'started_at' => now(),
        ]);

        $ad->increment('impressions');

        return response()->json([
            'verification_token' => $view->verification_token,
            'duration_seconds' => $ad->duration_seconds,
            'started_at' => $view->started_at,
        ], 201);
    }

    public function verifyPtcView(Request $request, int $id): JsonResponse
    {
        $data = $request->validate(['verification_token' => ['required', 'string']]);
        $ad = PtcAd::findOrFail($id);

        $view = PtcView::where('ptc_ad_id', $ad->id)
            ->where('user_id', $request->user()->id)
            ->where('verification_token', $data['verification_token'])
            ->firstOrFail();

        if ($view->rewarded) {
            return response()->json(['message' => 'Reward already claimed.'], 409);
        }

        // Strict server-side elapsed timer check (never trust client timers)
        $elapsed = $view->started_at->diffInSeconds(now());
        if ($elapsed < $ad->duration_seconds) {
            return response()->json([
                'message' => 'Please wait for the full ad duration before claiming.',
                'remaining_seconds' => $ad->duration_seconds - $elapsed,
            ], 422);
        }

        $tx = DB::transaction(function () use ($view, $ad, $request) {
            $view->update(['completed_at' => now(), 'rewarded' => true]);
            $ad->increment('clicks');

            return $this->walletService->credit(
                $request->user()->id,
                (float) $ad->reward_amount,
                'PTC_REWARD',
                "PTC View: {$ad->title}",
                'ptc_ads',
                (string) $ad->id,
                "ptc_{$view->id}"
            );
        });

        return response()->json(['message' => 'PTC reward credited.', 'transaction' => $tx]);
    }

    public function shortLinks(Request $request): JsonResponse
    {
        $today = now()->toDateString();
        $completedIds = ShortLinkCompletion::where('user_id', $request->user()->id)
            ->whereDate('completion_date', $today)
            ->pluck('short_link_id')
            ->all();

        $links = ShortLink::where('enabled', true)->get()->map(function ($link) use ($completedIds) {
            $link->completed_today = in_array($link->id, $completedIds, true);
            return $link;
        });

        return response()->json(['short_links' => $links]);
    }

    public function completeShortLink(Request $request, int $id): JsonResponse
    {
        $link = ShortLink::where('enabled', true)->findOrFail($id);
        $today = now()->toDateString();

        $exists = ShortLinkCompletion::where('short_link_id', $link->id)
            ->where('user_id', $request->user()->id)
            ->whereDate('completion_date', $today)
            ->exists();

        if ($exists) {
            return response()->json(['message' => 'Short link already completed today.'], 409);
        }

        $ipHash = hash('sha256', (string) $request->ip());
        $tx = DB::transaction(function () use ($link, $request, $today, $ipHash) {
            ShortLinkCompletion::create([
                'short_link_id' => $link->id,
                'user_id' => $request->user()->id,
                'completion_date' => $today,
                'ip_hash' => $ipHash,
            ]);

            return $this->walletService->credit(
                $request->user()->id,
                (float) $link->reward_amount,
                'SHORT_LINK',
                "Short Link: {$link->title}",
                'short_links',
                (string) $link->id,
                "sl_{$link->id}_{$request->user()->id}_{$today}"
            );
        });

        return response()->json(['message' => 'Short link reward credited.', 'transaction' => $tx]);
    }

    public function surveys(Request $request): JsonResponse
    {
        $completedIds = SurveySubmission::where('user_id', $request->user()->id)
            ->pluck('survey_id')
            ->all();

        $surveys = Survey::where('enabled', true)
            ->where('min_level', '<=', $request->user()->account_level)
            ->get()
            ->map(function ($s) use ($completedIds) {
                $s->completed = in_array($s->id, $completedIds, true);
                return $s;
            });

        return response()->json(['surveys' => $surveys]);
    }

    public function submitSurvey(Request $request, int $id): JsonResponse
    {
        $survey = Survey::where('enabled', true)->findOrFail($id);
        $data = $request->validate(['answers' => ['required', 'array', 'min:1']]);

        if ($request->user()->account_level < $survey->min_level) {
            return response()->json(['message' => 'Your account level is not eligible for this survey.'], 403);
        }

        if (SurveySubmission::where('survey_id', $survey->id)->where('user_id', $request->user()->id)->exists()) {
            return response()->json(['message' => 'Survey already completed.'], 409);
        }

        $tx = DB::transaction(function () use ($survey, $data, $request) {
            SurveySubmission::create([
                'survey_id' => $survey->id,
                'user_id' => $request->user()->id,
                'answers' => $data['answers'],
                'reward_amount' => $survey->reward_amount,
                'status' => 'APPROVED',
            ]);

            return $this->walletService->credit(
                $request->user()->id,
                (float) $survey->reward_amount,
                'SURVEY_REWARD',
                "Survey: {$survey->title}",
                'surveys',
                (string) $survey->id,
                "survey_{$survey->id}_{$request->user()->id}"
            );
        });

        return response()->json(['message' => 'Survey completed and rewarded.', 'transaction' => $tx]);
    }

    public function checkInStatus(Request $request): JsonResponse
    {
        $user = $request->user();
        $today = now()->toDateString();
        $channel = EarningChannel::where('slug', 'daily_checkin')->first();
        $baseReward = (float) ($channel?->reward_amount ?? 0.10);

        return response()->json([
            'streak' => (int) $user->check_in_streak,
            'checked_in_today' => $user->last_check_in_date?->toDateString() === $today,
            'next_day' => ($user->check_in_streak % 7) + 1,
            'next_reward' => round($baseReward * (1 + (($user->check_in_streak % 7) * 0.25)), 4),
            'history' => DailyCheckin::where('user_id', $user->id)->latest('checkin_date')->limit(14)->get(),
        ]);
    }

    public function claimCheckIn(Request $request): JsonResponse
    {
        $user = $request->user();
        $today = now()->toDateString();
        if (DailyCheckin::where('user_id', $user->id)->whereDate('checkin_date', $today)->exists()) {
            return response()->json(['message' => 'Already checked in today.'], 409);
        }

        $yesterday = now()->subDay()->toDateString();
        $streak = ($user->last_check_in_date?->toDateString() === $yesterday)
            ? $user->check_in_streak + 1
            : 1;
        $dayNumber = (($streak - 1) % 7) + 1;

        $channel = EarningChannel::where('slug', 'daily_checkin')->first();
        $baseReward = (float) ($channel?->reward_amount ?? 0.10);
        $reward = round($baseReward * (1 + (($dayNumber - 1) * 0.25)), 4);

        $tx = DB::transaction(function () use ($user, $today, $streak, $dayNumber, $reward) {
            DailyCheckin::create([
                'user_id' => $user->id,
                'checkin_date' => $today,
                'day_number' => $dayNumber,
                'reward_amount' => $reward,
            ]);

            $user->update(['check_in_streak' => $streak, 'last_check_in_date' => $today]);

            return $this->walletService->credit(
                $user->id,
                $reward,
                'DAILY_CHECKIN',
                "Daily Check-In (Day {$dayNumber})",
                'daily_checkin',
                $today,
                "checkin_{$user->id}_{$today}"
            );
        });

        return response()->json(['message' => 'Daily check-in claimed.', 'streak' => $streak, 'reward' => $reward, 'transaction' => $tx]);
    }

    public function socialTasks(): JsonResponse
    {
        return response()->json(['tasks' => SocialTask::where('enabled', true)->latest()->get()]);
    }

    public function submitSocialTask(Request $request, int $id): JsonResponse
    {
        $task = SocialTask::where('enabled', true)->findOrFail($id);
        $data = $request->validate(['proof' => ['required', 'string', 'max:500']]);

        $today = now()->toDateString();
        $tx = $this->walletService->credit(
            $request->user()->id,
            (float) $task->reward_amount,
            'SOCIAL_TASK',
            "Social Task: {$task->title}",
            'social_tasks',
            (string) $task->id,
            "st_{$task->id}_{$request->user()->id}_{$today}"
        );

        return response()->json(['message' => 'Social task verified.', 'transaction' => $tx]);
    }

    public function history(Request $request): JsonResponse
    {
        return response()->json([
            'history' => WalletTransaction::where('user_id', $request->user()->id)
                ->whereNotNull('channel_slug')
                ->latest()
                ->paginate(30),
        ]);
    }
}
