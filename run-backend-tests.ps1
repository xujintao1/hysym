# 后端接口测试运行脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "商贸城会员系统 - 后端接口测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Java版本
Write-Host "检查Java版本..." -ForegroundColor Yellow
java -version
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: 未找到Java，请确保已安装Java 17或更高版本" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 获取当前目录
$currentDir = Get-Location

# 检查是否已经在backend目录
if ($currentDir.Path -notlike "*\backend") {
    # 如果不在backend目录，则进入
    if (Test-Path "backend") {
        Set-Location backend
    }
}

Write-Host "选择测试运行模式:" -ForegroundColor Green
Write-Host "1. 运行所有测试"
Write-Host "2. 运行品牌管理测试"
Write-Host "3. 运行分类管理测试"
Write-Host "4. 运行轮播图管理测试"
Write-Host "5. 运行优惠券管理测试"
Write-Host "6. 运行活动管理测试"
Write-Host "7. 运行拼团管理测试"
Write-Host "8. 运行会员等级管理测试"
Write-Host "9. 运行导航管理测试"
Write-Host "10. 运行图片上传测试"
Write-Host ""

$choice = Read-Host "请输入选项 (1-10)"

switch ($choice) {
    "1" {
        Write-Host "运行所有测试..." -ForegroundColor Yellow
        mvn test
    }
    "2" {
        Write-Host "运行品牌管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=BrandControllerTest
    }
    "3" {
        Write-Host "运行分类管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=CategoryControllerTest
    }
    "4" {
        Write-Host "运行轮播图管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=BannerControllerTest
    }
    "5" {
        Write-Host "运行优惠券管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=CouponControllerTest
    }
    "6" {
        Write-Host "运行活动管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=PromotionControllerTest
    }
    "7" {
        Write-Host "运行拼团管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=GroupBuyingControllerTest
    }
    "8" {
        Write-Host "运行会员等级管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=MemberLevelControllerTest
    }
    "9" {
        Write-Host "运行导航管理测试..." -ForegroundColor Yellow
        mvn test -Dtest=NavigationItemControllerTest
    }
    "10" {
        Write-Host "运行图片上传测试..." -ForegroundColor Yellow
        mvn test -Dtest=UploadControllerTest
    }
    default {
        Write-Host "无效选项，运行所有测试..." -ForegroundColor Yellow
        mvn test
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 返回根目录
Set-Location ..
