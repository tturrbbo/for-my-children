from django import forms
from django.contrib.auth import authenticate
from django.contrib.auth.forms import PasswordChangeForm

from team_finder.constants import USER_NAME_MAX_LENGTH, USER_SURNAME_MAX_LENGTH
from users.models import User
from users.helpers import fix_phone
from users.validators import check_github


class SignupForm(forms.Form):
    name = forms.CharField(max_length=USER_NAME_MAX_LENGTH, label="Имя")
    surname = forms.CharField(max_length=USER_SURNAME_MAX_LENGTH, label="Фамилия")
    email = forms.EmailField(label="Email")
    password = forms.CharField(widget=forms.PasswordInput, label="Пароль")

    def clean_email(self):
        mail = self.cleaned_data["email"]
        if User.objects.filter(email=mail).exists():
            raise forms.ValidationError("Такой email уже занят.")
        return mail

    def save(self):
        data = self.cleaned_data
        return User.objects.create_user(
            email=data["email"],
            password=data["password"],
            name=data["name"],
            surname=data["surname"],
        )


class SigninForm(forms.Form):
    email = forms.EmailField(label="Email")
    password = forms.CharField(widget=forms.PasswordInput, label="Пароль")

    def __init__(self, *args, http_request=None, **kwargs):
        self.http_request = http_request
        super().__init__(*args, **kwargs)

    def clean(self):
        data = super().clean()
        mail, password = data.get("email"), data.get("password")
        if mail and password:
            self.account = authenticate(self.http_request, email=mail, password=password)
            if self.account is None:
                raise forms.ValidationError("Неверный email или пароль")
        return data


class EditProfileForm(forms.ModelForm):
    class Meta:
        model = User
        fields = ["name", "surname", "avatar", "about", "phone", "github_url"]
        labels = {
            "name": "Имя",
            "surname": "Фамилия",
            "avatar": "Аватар",
            "about": "О себе",
            "phone": "Телефон",
            "github_url": "Ссылка на GitHub",
        }

    def clean_phone(self):
        raw = self.cleaned_data["phone"]
        normalized = fix_phone(raw)
        if normalized is None:
            raise forms.ValidationError("Формат: 8XXXXXXXXXX или +7XXXXXXXXXX")
        taken = User.objects.filter(phone=normalized)
        if self.instance.pk:
            taken = taken.exclude(pk=self.instance.pk)
        if taken.exists():
            raise forms.ValidationError("Этот номер уже используется.")
        return normalized

    def clean_github_url(self):
        link = self.cleaned_data.get("github_url", "")
        check_github(link)
        return link


class ChangePasswordForm(PasswordChangeForm):
    pass
