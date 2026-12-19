<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\DashboardController;
use App\Http\Controllers\Api\EarnController;
use App\Http\Controllers\Api\SocialController;
use App\Http\Controllers\Api\WalletController;

/*
|--------------------------------------------------------------------------
| MiniSocial Shared REST API (Mobile App + Web PWA)
|--------------------------------------------------------------------------
*/

Route::prefix('auth')->group(function () {
    Route::post('/register', [AuthController::class, 'register'])->middleware('throttle:10,1');
    Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:10,1');
    Route::post('/google', [AuthController::class, 'googleLogin'])->middleware('throttle:15,1');
});

// Public catalog endpoints (synced with Admin Panel)
Route::get('/earn/channels', [EarnController::class, 'channels']);
Route::get('/payment-methods', [WalletController::class, 'paymentMethods']);
Route::get('/announcements', [DashboardController::class, 'announcements']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/auth/logout', [AuthController::class, 'logout']);
    Route::post('/auth/google/link', [AuthController::class, 'linkGoogle']);

    Route::get('/user/profile', [AuthController::class, 'profile']);
    Route::put('/user/profile', [AuthController::class, 'updateProfile']);
    Route::get('/dashboard', [DashboardController::class, 'index']);
    Route::get('/notifications', [DashboardController::class, 'notifications']);
    Route::post('/notifications/{id}/read', [DashboardController::class, 'markNotificationRead']);
    Route::get('/referrals', [DashboardController::class, 'referrals']);
    Route::get('/tickets', [DashboardController::class, 'tickets']);
    Route::post('/tickets', [DashboardController::class, 'createTicket']);

    // Multi-Income Hub (All 15 Channels)
    Route::prefix('earn')->group(function () {
        Route::get('/jobs', [EarnController::class, 'jobs']);
        Route::post('/jobs/{id}/submit', [EarnController::class, 'submitJob']);
        Route::get('/ptc', [EarnController::class, 'ptcAds']);
        Route::post('/ptc/{id}/start', [EarnController::class, 'startPtcView']);
        Route::post('/ptc/{id}/verify', [EarnController::class, 'verifyPtcView']);
        Route::get('/short-links', [EarnController::class, 'shortLinks']);
        Route::post('/short-links/{id}/complete', [EarnController::class, 'completeShortLink']);
        Route::get('/surveys', [EarnController::class, 'surveys']);
        Route::post('/surveys/{id}/submit', [EarnController::class, 'submitSurvey']);
        Route::get('/checkin', [EarnController::class, 'checkInStatus']);
        Route::post('/checkin/claim', [EarnController::class, 'claimCheckIn']);
        Route::get('/social-tasks', [EarnController::class, 'socialTasks']);
        Route::post('/social-tasks/{id}/submit', [EarnController::class, 'submitSocialTask']);
        Route::get('/history', [EarnController::class, 'history']);
    });

    // Facebook-Style Social Module
    Route::prefix('social')->group(function () {
        Route::get('/feed', [SocialController::class, 'feed']);
        Route::post('/posts', [SocialController::class, 'createPost']);
        Route::delete('/posts/{id}', [SocialController::class, 'deletePost']);
        Route::post('/posts/{id}/like', [SocialController::class, 'toggleLike']);
        Route::post('/posts/{id}/share', [SocialController::class, 'sharePost']);
        Route::get('/posts/{id}/comments', [SocialController::class, 'comments']);
        Route::post('/posts/{id}/comments', [SocialController::class, 'addComment']);
        Route::delete('/comments/{id}', [SocialController::class, 'deleteComment']);
        Route::post('/comments/{id}/like', [SocialController::class, 'likeComment']);
        Route::get('/stories', [SocialController::class, 'stories']);
        Route::post('/stories', [SocialController::class, 'createStory']);
        Route::post('/stories/{id}/view', [SocialController::class, 'viewStory']);
        Route::post('/stories/{id}/react', [SocialController::class, 'reactStory']);
        Route::delete('/stories/{id}', [SocialController::class, 'deleteStory']);
        Route::get('/members', [SocialController::class, 'members']);
        Route::post('/members/{id}/follow', [SocialController::class, 'toggleFollow']);
    });

    // Wallet & Immutable Ledger
    Route::prefix('wallet')->group(function () {
        Route::get('/', [WalletController::class, 'summary']);
        Route::get('/transactions', [WalletController::class, 'transactions']);
        Route::get('/deposits', [WalletController::class, 'deposits']);
        Route::post('/deposit', [WalletController::class, 'requestDeposit']);
        Route::get('/withdrawals', [WalletController::class, 'withdrawals']);
        Route::post('/withdraw', [WalletController::class, 'requestWithdrawal']);
    });
});
