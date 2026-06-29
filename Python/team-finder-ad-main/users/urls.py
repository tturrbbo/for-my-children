from django.urls import path

from users import views

app_name = "users"

urlpatterns = [
    path("register/", views.signup, name="register"),
    path("login/", views.signin, name="login"),
    path("logout/", views.signout, name="logout"),
    path("list/", views.users_list, name="participants_list"),
    path("<int:user_id>/", views.profile, name="user_detail"),
    path("edit-profile/", views.edit_profile, name="edit_profile"),
    path("change-password/", views.change_password, name="change_password"),
]
