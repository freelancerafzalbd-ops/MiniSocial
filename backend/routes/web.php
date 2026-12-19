<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Web\SiteController;
use App\Http\Controllers\Web\InstallerController;
use App\Http\Controllers\Web\Admin\AdminAuthController;
use App\Http\Controllers\Web\Admin\AdminDashboardController;

/*
|--------------------------------------------------------------------------
| One-Time Browser-Based Installer (/install)
|--------------------------------------------------------------------------
*/
Route::prefix('install')->group(function () {
    Route::get('/', [InstallerController::class, 'index'])->name('install.index');
    Route::post('/test-db', [InstallerController::class, 'testDatabase'])->name('install.test-db');
    Route::post('/run', [InstallerController::class, 'install'])->name('install.run');
});

/*
|--------------------------------------------------------------------------
| Public Website Pages (30-page MiniSocial Specification)
|--------------------------------------------------------------------------
*/
Route::get('/', [SiteController::class, 'home'])->name('home');
Route::get('/about', [SiteController::class, 'page'])->defaults('slug', 'about')->name('about');
Route::get('/how-it-works', [SiteController::class, 'page'])->defaults('slug', 'how-it-works')->name('how');
Route::get('/earning-methods', [SiteController::class, 'earnHub'])->name('earning-methods');
Route::get('/multi-income-hub', [SiteController::class, 'earnHub'])->name('earn-hub');
Route::get('/micro-jobs', [SiteController::class, 'microJobs'])->name('micro-jobs');
Route::get('/ptc', [SiteController::class, 'ptc'])->name('ptc');
Route::get('/short-links', [SiteController::class, 'shortLinks'])->name('short-links');
Route::get('/surveys', [SiteController::class, 'surveys'])->name('surveys');
Route::get('/social-tasks', [SiteController::class, 'socialTasks'])->name('social-tasks');
Route::get('/referrals', [SiteController::class, 'referrals'])->name('referrals');
Route::get('/membership-plans', [SiteController::class, 'plans'])->name('plans');
Route::get('/leaderboard', [SiteController::class, 'leaderboard'])->name('leaderboard');
Route::get('/blog', [SiteController::class, 'blog'])->name('blog');
Route::get('/contact', [SiteController::class, 'contact'])->name('contact');
Route::post('/contact', [SiteController::class, 'submitContact'])->name('contact.submit');
Route::get('/faq', [SiteController::class, 'faq'])->name('faq');
Route::get('/terms', [SiteController::class, 'page'])->defaults('slug', 'terms')->name('terms');
Route::get('/privacy', [SiteController::class, 'page'])->defaults('slug', 'privacy')->name('privacy');

// Member Auth Pages
Route::get('/login', [SiteController::class, 'showLogin'])->name('login');
Route::post('/login', [SiteController::class, 'login'])->name('login.submit');
Route::get('/register', [SiteController::class, 'showRegister'])->name('register');
Route::post('/register', [SiteController::class, 'register'])->name('register.submit');
Route::get('/forgot-password', [SiteController::class, 'showForgot'])->name('password.request');
Route::get('/auth/google', [SiteController::class, 'redirectToGoogle'])->name('auth.google');
Route::get('/auth/google/callback', [SiteController::class, 'handleGoogleCallback'])->name('auth.google.callback');

Route::middleware('auth')->group(function () {
    Route::post('/logout', [SiteController::class, 'logout'])->name('logout');
    Route::get('/dashboard', [SiteController::class, 'dashboard'])->name('dashboard');
    Route::get('/social', [SiteController::class, 'socialFeed'])->name('social');
    Route::get('/profile', [SiteController::class, 'profile'])->name('profile');
    Route::get('/wallet', [SiteController::class, 'wallet'])->name('wallet');
    Route::get('/deposit', [SiteController::class, 'wallet'])->defaults('tab', 'deposit')->name('deposit');
    Route::get('/withdraw', [SiteController::class, 'wallet'])->defaults('tab', 'withdraw')->name('withdraw');
    Route::get('/transactions', [SiteController::class, 'wallet'])->defaults('tab', 'ledger')->name('transactions');
    Route::get('/notifications', [SiteController::class, 'notifications'])->name('notifications');
    Route::get('/support', [SiteController::class, 'support'])->name('support');
});

/*
|--------------------------------------------------------------------------
| Super Admin Panel (/admin)
|--------------------------------------------------------------------------
*/
Route::prefix('admin')->name('admin.')->group(function () {
    Route::get('/login', [AdminAuthController::class, 'showLogin'])->name('login');
    Route::post('/login', [AdminAuthController::class, 'login'])->middleware('throttle:8,1')->name('login.submit');

    Route::middleware(['auth', 'admin'])->group(function () {
        Route::post('/logout', [AdminAuthController::class, 'logout'])->name('logout');
        Route::get('/', [AdminDashboardController::class, 'index'])->name('dashboard');
        Route::get('/users', [AdminDashboardController::class, 'users'])->name('users');
        Route::post('/users/{id}/status', [AdminDashboardController::class, 'toggleUserStatus'])->name('users.status');
        Route::post('/users/{id}/balance', [AdminDashboardController::class, 'adjustBalance'])->name('users.balance');

        Route::get('/channels', [AdminDashboardController::class, 'channels'])->name('channels');
        Route::post('/channels/{id}', [AdminDashboardController::class, 'updateChannel'])->name('channels.update');

        Route::get('/jobs', [AdminDashboardController::class, 'jobs'])->name('jobs');
        Route::post('/jobs', [AdminDashboardController::class, 'storeJob'])->name('jobs.store');
        Route::delete('/jobs/{id}', [AdminDashboardController::class, 'deleteJob'])->name('jobs.delete');
        Route::post('/submissions/{id}/review', [AdminDashboardController::class, 'reviewSubmission'])->name('submissions.review');

        Route::get('/ptc', [AdminDashboardController::class, 'ptc'])->name('ptc');
        Route::post('/ptc', [AdminDashboardController::class, 'storePtc'])->name('ptc.store');

        Route::get('/short-links', [AdminDashboardController::class, 'shortLinks'])->name('short-links');
        Route::post('/short-links', [AdminDashboardController::class, 'storeShortLink'])->name('short-links.store');

        Route::get('/surveys', [AdminDashboardController::class, 'surveys'])->name('surveys');
        Route::post('/surveys', [AdminDashboardController::class, 'storeSurvey'])->name('surveys.store');

        Route::get('/social', [AdminDashboardController::class, 'social'])->name('social');
        Route::delete('/posts/{id}', [AdminDashboardController::class, 'deletePost'])->name('posts.delete');
        Route::delete('/stories/{id}', [AdminDashboardController::class, 'deleteStory'])->name('stories.delete');

        Route::get('/wallet', [AdminDashboardController::class, 'wallet'])->name('wallet');
        Route::post('/deposits/{id}/review', [AdminDashboardController::class, 'reviewDeposit'])->name('deposits.review');
        Route::post('/withdrawals/{id}/review', [AdminDashboardController::class, 'reviewWithdrawal'])->name('withdrawals.review');

        Route::get('/payments', [AdminDashboardController::class, 'payments'])->name('payments');
        Route::post('/payments/{id}', [AdminDashboardController::class, 'updatePayment'])->name('payments.update');

        Route::get('/settings', [AdminDashboardController::class, 'settings'])->name('settings');
        Route::post('/settings', [AdminDashboardController::class, 'updateSettings'])->name('settings.update');

        Route::get('/announcements', [AdminDashboardController::class, 'announcements'])->name('announcements');
        Route::post('/announcements', [AdminDashboardController::class, 'storeAnnouncement'])->name('announcements.store');
        Route::get('/tickets', [AdminDashboardController::class, 'tickets'])->name('tickets');
        Route::post('/tickets/{id}/reply', [AdminDashboardController::class, 'replyTicket'])->name('tickets.reply');
        Route::get('/audit-logs', [AdminDashboardController::class, 'auditLogs'])->name('audit-logs');
    });
});
