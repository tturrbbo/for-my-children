from http import HTTPStatus

from django.contrib.auth.decorators import login_required
from django.http import JsonResponse
from django.shortcuts import get_object_or_404, redirect, render
from django.views.decorators.http import require_GET, require_POST

from projects.constants import SKILL_AUTOCOMPLETE_LIMIT, STATUS_CLOSED, STATUS_OPEN
from projects.forms import ProjectForm
from projects.models import Project, Skill
from projects.services import read_request_body
from users.services import paginate


def home(request):
    queryset = Project.objects.select_related("owner").prefetch_related("participants")
    active_skill = request.GET.get("skill", "").strip()
    if active_skill:
        queryset = queryset.filter(skills__name=active_skill).distinct()
    all_skills = Skill.objects.order_by("name").values_list("name", flat=True)
    page = paginate(queryset, request)
    return render(
        request,
        "projects/project_list.html",
        {
            "projects": page,
            "page_obj": page,
            "all_skills": all_skills,
            "active_skill": active_skill,
        },
    )


def show(request, project_id):
    project = get_object_or_404(
        Project.objects.select_related("owner").prefetch_related("participants", "skills"),
        pk=project_id,
    )
    return render(request, "projects/project-details.html", {"project": project})


@login_required
def create(request):
    form = ProjectForm(request.POST or None)
    if form.is_valid():
        project = form.save(commit=False)
        project.owner = request.user
        project.save()
        project.participants.add(request.user)
        return redirect("projects:project_detail", project_id=project.pk)
    return render(request, "projects/create-project.html", {"form": form, "is_edit": False})


@login_required
def edit(request, project_id):
    project = get_object_or_404(Project, pk=project_id)
    if project.owner_id != request.user.pk and not request.user.is_staff:
        return redirect("projects:project_detail", project_id=project.pk)
    form = ProjectForm(request.POST or None, instance=project)
    if form.is_valid():
        form.save()
        return redirect("projects:project_detail", project_id=project.pk)
    return render(request, "projects/create-project.html", {"form": form, "is_edit": True})


@login_required
@require_POST
def close(request, project_id):
    project = get_object_or_404(Project, pk=project_id)
    if project.owner_id != request.user.pk or project.status != STATUS_OPEN:
        return JsonResponse({"status": "error"}, status=HTTPStatus.FORBIDDEN)
    project.status = STATUS_CLOSED
    project.save(update_fields=["status"])
    return JsonResponse({"status": "ok", "project_status": STATUS_CLOSED})


@login_required
@require_POST
def join_toggle(request, project_id):
    project = get_object_or_404(Project, pk=project_id)
    if project.owner_id == request.user.pk:
        return JsonResponse({"status": "error"}, status=HTTPStatus.BAD_REQUEST)
    joined = project.participants.filter(pk=request.user.pk).exists()
    if joined:
        project.participants.remove(request.user)
        return JsonResponse({"status": "ok", "participant": False})
    project.participants.add(request.user)
    return JsonResponse({"status": "ok", "participant": True})


@require_GET
def skill_hints(request):
    query = request.GET.get("q", "").strip()
    skills = Skill.objects.filter(name__istartswith=query).order_by("name")[
        :SKILL_AUTOCOMPLETE_LIMIT
    ]
    return JsonResponse(list(skills.values("id", "name")), safe=False)


@login_required
@require_POST
def skill_attach(request, project_id):
    project = get_object_or_404(Project, pk=project_id)
    if project.owner_id != request.user.pk:
        return JsonResponse({"status": "error"}, status=HTTPStatus.FORBIDDEN)

    data = read_request_body(request)
    skill_id = data.get("skill_id")
    skill_name = (data.get("name") or "").strip()
    created = False

    if skill_id:
        skill = get_object_or_404(Skill, pk=skill_id)
    elif skill_name:
        skill, created = Skill.objects.get_or_create(name=skill_name)
    else:
        return JsonResponse({"status": "error"}, status=HTTPStatus.BAD_REQUEST)

    added = False
    if not project.skills.filter(pk=skill.pk).exists():
        project.skills.add(skill)
        added = True

    return JsonResponse(
        {
            "skill_id": skill.pk,
            "id": skill.pk,
            "name": skill.name,
            "created": created,
            "added": added,
        }
    )


@login_required
@require_POST
def skill_detach(request, project_id, skill_id):
    project = get_object_or_404(Project, pk=project_id)
    if project.owner_id != request.user.pk:
        return JsonResponse({"status": "error"}, status=HTTPStatus.FORBIDDEN)
    skill = get_object_or_404(Skill, pk=skill_id)
    if not project.skills.filter(pk=skill.pk).exists():
        return JsonResponse({"status": "error"}, status=HTTPStatus.NOT_FOUND)
    project.skills.remove(skill)
    return JsonResponse({"status": "ok"})
