from django.contrib.auth import login, logout
from django.contrib.auth.decorators import login_required
from django.shortcuts import get_object_or_404, redirect, render

from users.forms import ChangePasswordForm, EditProfileForm, SigninForm, SignupForm
from users.models import User
from users.services import paginate


def signup(request):
    form = SignupForm(request.POST or None)
    if form.is_valid():
        form.save()
        return redirect("users:login")
    return render(request, "users/register.html", {"form": form})


def signin(request):
    if request.user.is_authenticated:
        return redirect("projects:project_list")
    form = SigninForm(request.POST or None, http_request=request)
    if form.is_valid():
        login(request, form.account)
        return redirect("projects:project_list")
    return render(request, "users/login.html", {"form": form})


def signout(request):
    logout(request)
    return redirect("projects:project_list")


def profile(request, user_id):
    person = get_object_or_404(User, pk=user_id)
    return render(request, "users/user-details.html", {"user": person})


@login_required
def edit_profile(request):
    current_user = request.user
    form = EditProfileForm(
        request.POST or None,
        request.FILES or None,
        instance=current_user,
    )
    if form.is_valid():
        form.save()
        return redirect("users:user_detail", user_id=current_user.pk)
    return render(
        request,
        "users/edit_profile.html",
        {"form": form, "user": current_user},
    )


@login_required
def change_password(request):
    current_user = request.user
    form = ChangePasswordForm(current_user, request.POST or None)
    if form.is_valid():
        form.save()
        return redirect("users:user_detail", user_id=current_user.pk)
    return render(request, "users/change_password.html", {"form": form})


def users_list(request):
    people = User.objects.order_by("-id")
    page = paginate(people, request)
    return render(
        request,
        "users/participants.html",
        {"participants": page, "page_obj": page},
    )
