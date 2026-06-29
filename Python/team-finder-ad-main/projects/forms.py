from django import forms

from projects.constants import PROJECT_STATUS_FORM_CHOICES
from projects.models import Project
from users.validators import check_github


class ProjectForm(forms.ModelForm):
    class Meta:
        model = Project
        fields = ["name", "description", "github_url", "status"]
        labels = {
            "name": "Название проекта",
            "description": "Описание проекта",
            "github_url": "Ссылка на GitHub",
            "status": "Статус",
        }
        widgets = {
            "description": forms.Textarea(attrs={"rows": 5}),
            "status": forms.Select(choices=PROJECT_STATUS_FORM_CHOICES),
        }

    def clean_name(self):
        title = self.cleaned_data["name"].strip()
        if not title:
            raise forms.ValidationError("Название обязательно")
        return title

    def clean_github_url(self):
        link = self.cleaned_data.get("github_url", "")
        check_github(link)
        return link
