from django.urls import path

from projects import views

app_name = "projects"

urlpatterns = [
    path("list/", views.home, name="project_list"),
    path("create-project/", views.create, name="project_create"),
    path("skills/", views.skill_hints, name="skills_autocomplete"),
    path("<int:project_id>/", views.show, name="project_detail"),
    path("<int:project_id>/edit/", views.edit, name="project_edit"),
    path("<int:project_id>/complete/", views.close, name="project_complete"),
    path("<int:project_id>/toggle-participate/", views.join_toggle, name="project_toggle_participate"),
    path("<int:project_id>/skills/add/", views.skill_attach, name="project_skill_add"),
    path("<int:project_id>/skills/<int:skill_id>/remove/", views.skill_detach, name="project_skill_remove"),
]
