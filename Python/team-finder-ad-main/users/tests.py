from django.test import Client, TestCase
from django.urls import reverse

from projects.constants import STATUS_OPEN
from projects.models import Project, Skill
from users.models import User


class UsersAppTest(TestCase):
    def setUp(self):
        self.client = Client()
        self.user = User.objects.create_user(
            email="test@example.com",
            password="password123",
            name="Тест",
            surname="Пользователь",
            phone="+79001234567",
        )
        self.skill = Skill.objects.create(name="Python")
        self.project = Project.objects.create(
            name="Тестовый проект",
            description="Описание",
            owner=self.user,
            status=STATUS_OPEN,
        )
        self.project.participants.add(self.user)
        self.project.skills.add(self.skill)

    def test_project_list_page(self):
        response = self.client.get(reverse("projects:project_list"))
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Тестовый проект")

    def test_project_list_skill_filter(self):
        response = self.client.get(reverse("projects:project_list"), {"skill": "Python"})
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Тестовый проект")

        response = self.client.get(reverse("projects:project_list"), {"skill": "Java"})
        self.assertNotContains(response, "Тестовый проект")

    def test_registration_and_login(self):
        response = self.client.post(
            reverse("users:register"),
            {
                "name": "Новый",
                "surname": "Юзер",
                "email": "new@example.com",
                "password": "secret123",
            },
        )
        self.assertRedirects(response, reverse("users:login"))
        self.assertTrue(User.objects.filter(email="new@example.com").exists())

        response = self.client.post(
            reverse("users:login"),
            {"email": "new@example.com", "password": "secret123"},
        )
        self.assertEqual(response.status_code, 302)

    def test_project_skill_add(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_skill_add", args=[self.project.id]),
            data='{"name": "Django"}',
            content_type="application/json",
        )
        self.assertEqual(response.status_code, 200)
        data = response.json()
        self.assertTrue(data["added"])
        self.assertEqual(Skill.objects.filter(name="Django").count(), 1)

    def test_user_profile_page(self):
        response = self.client.get(reverse("users:user_detail", args=[self.user.id]))
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Тест Пользователь")

    def test_participants_list_page(self):
        response = self.client.get(reverse("users:participants_list"))
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Тест Пользователь")

    def test_edit_profile_requires_login(self):
        response = self.client.get(reverse("users:edit_profile"))
        self.assertEqual(response.status_code, 302)

    def test_phone_validation_on_profile_edit(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("users:edit_profile"),
            {
                "name": "Тест",
                "surname": "Пользователь",
                "about": "",
                "phone": "invalid",
                "github_url": "",
            },
        )
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Формат")

    def test_login_wrong_password(self):
        response = self.client.post(
            reverse("users:login"),
            {"email": "test@example.com", "password": "wrong"},
        )
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Неверный email или пароль")

    def test_logout_redirects_to_project_list(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.get(reverse("users:logout"))
        self.assertRedirects(response, reverse("projects:project_list"))

    def test_project_list_pagination(self):
        for i in range(13):
            project = Project.objects.create(
                name=f"Проект {i}",
                owner=self.user,
                status=STATUS_OPEN,
            )
            project.participants.add(self.user)
        response = self.client.get(reverse("projects:project_list"))
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Страница 1 из 2")

    def test_guest_cannot_create_project(self):
        response = self.client.get(reverse("projects:project_create"))
        self.assertEqual(response.status_code, 302)

    def test_edit_profile_saves_data(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("users:edit_profile"),
            {
                "name": "Тест",
                "surname": "Обновлён",
                "about": "Новое описание",
                "phone": "89007654321",
                "github_url": "https://github.com/testuser",
            },
        )
        self.assertRedirects(response, reverse("users:user_detail", args=[self.user.pk]))
        self.user.refresh_from_db()
        self.assertEqual(self.user.surname, "Обновлён")
        self.assertEqual(self.user.phone, "+79007654321")
        self.assertEqual(self.user.about, "Новое описание")

    def test_participants_pagination(self):
        for i in range(12):
            User.objects.create_user(
                email=f"extra{i}@example.com",
                password="password123",
                name=f"Юзер{i}",
                surname="Тест",
                phone=f"+790000{i:04d}",
            )
        response = self.client.get(reverse("users:participants_list"))
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Страница 1 из 2")

    def test_change_password_requires_login(self):
        response = self.client.get(reverse("users:change_password"))
        self.assertEqual(response.status_code, 302)

    def test_change_password_success(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("users:change_password"),
            {
                "old_password": "password123",
                "new_password1": "newpass456",
                "new_password2": "newpass456",
            },
        )
        self.assertRedirects(response, reverse("users:user_detail", args=[self.user.pk]))
        self.user.refresh_from_db()
        self.assertTrue(self.user.check_password("newpass456"))

    def test_change_password_wrong_old_password(self):
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("users:change_password"),
            {
                "old_password": "wrong",
                "new_password1": "newpass456",
                "new_password2": "newpass456",
            },
        )
        self.assertEqual(response.status_code, 200)
        self.user.refresh_from_db()
        self.assertTrue(self.user.check_password("password123"))

    def test_phone_duplicate_8_and_plus7(self):
        User.objects.create_user(
            email="other@example.com",
            password="password123",
            name="Другой",
            surname="Юзер",
            phone="+79005556677",
        )
        self.client.login(email="test@example.com", password="password123")
        response = self.client.post(
            reverse("users:edit_profile"),
            {
                "name": "Тест",
                "surname": "Пользователь",
                "about": "",
                "phone": "89005556677",
                "github_url": "",
            },
        )
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "используется")
