from random import randint

import pygame

# Константы для размеров поля и сетки:
SCREEN_WIDTH, SCREEN_HEIGHT = 640, 480
GRID_SIZE = 20
GRID_WIDTH = SCREEN_WIDTH // GRID_SIZE
GRID_HEIGHT = SCREEN_HEIGHT // GRID_SIZE

# Направления движения:
UP = (0, -1)
DOWN = (0, 1)
LEFT = (-1, 0)
RIGHT = (1, 0)

# Цвет фона - черный:
BOARD_BACKGROUND_COLOR = (0, 0, 0)

# Цвет границы ячейки
BORDER_COLOR = (93, 216, 228)

# Цвет яблока
APPLE_COLOR = (255, 0, 0)

# Цвет змейки
SNAKE_COLOR = (0, 255, 0)

# Скорость движения змейки:
SPEED = 20

# Настройка игрового окна:
screen = pygame.display.set_mode((SCREEN_WIDTH, SCREEN_HEIGHT), 0, 32)

# Заголовок окна игрового поля:
pygame.display.set_caption('Змейка')

# Настройка времени:
clock = pygame.time.Clock()


class GameObject:
    """Базовый класс для игровых объектов"""

    def __init__(self, position=None, body_color=None):
        """Инициализация игрового объекта"""
        self.position = position if position is not None else (0, 0)
        self.body_color = body_color

    def draw(self):
        """Отрисовка объекта на экране"""
        pass


class Apple(GameObject):
    """Класс яблока"""

    def __init__(self, position=None, body_color=APPLE_COLOR):
        """Инициализация яблока"""
        if position is None:
            position = self.randomize_position()
        super().__init__(position, body_color)

    def randomize_position(self):
        """Генерация случайной позиции"""
        coord_x = randint(0, GRID_WIDTH - 1) * GRID_SIZE
        coord_y = randint(0, GRID_HEIGHT - 1) * GRID_SIZE
        return (coord_x, coord_y)

    def draw(self):
        """Отрисовка яблока"""
        cell_rect = pygame.Rect(self.position, (GRID_SIZE, GRID_SIZE))
        pygame.draw.rect(screen, self.body_color, cell_rect)
        pygame.draw.rect(screen, BORDER_COLOR, cell_rect, 1)


class Snake(GameObject):
    """Класс змейки"""

    def __init__(self, position=None, body_color=SNAKE_COLOR):
        """Инициализация змейки"""
        if position is None:
            position = (SCREEN_WIDTH // 2, SCREEN_HEIGHT // 2)
        super().__init__(position, body_color)
        self.positions = [position]
        self.direction = RIGHT
        self.next_direction = None
        self.last = None

    def get_head_position(self):
        """Получение текущей позиции головы змейки"""
        return self.positions[0]

    def update_direction(self):
        """Обновление направления движения змейки"""
        if self.next_direction is not None:
            self.direction = self.next_direction
            self.next_direction = None

    def move(self):
        """
        Движение змейки.

        Добавляет новую голову в направлении движения и удаляет хвост.
        Сохраняет позицию удалённого хвоста для последующей отрисовки.
        """
        self.update_direction()
        pos_x, pos_y = self.get_head_position()
        new_head = (
            pos_x + self.direction[0] * GRID_SIZE,
            pos_y + self.direction[1] * GRID_SIZE
        )
        self.positions.insert(0, new_head)
        self.last = self.positions.pop()

    def grow(self):
        """Увеличение длины змейки"""
        if self.last is not None:
            self.positions.append(self.last)
            self.last = None

    def draw(self):
        """Отрисовка змейки на экране"""
        for segment_pos in self.positions[1:]:
            segment_rect = pygame.Rect(segment_pos, (GRID_SIZE, GRID_SIZE))
            pygame.draw.rect(screen, self.body_color, segment_rect)
            pygame.draw.rect(screen, BORDER_COLOR, segment_rect, 1)

        head_rect = pygame.Rect(self.positions[0], (GRID_SIZE, GRID_SIZE))
        pygame.draw.rect(screen, self.body_color, head_rect)
        pygame.draw.rect(screen, BORDER_COLOR, head_rect, 1)

        if self.last is not None:
            tail_rect = pygame.Rect(self.last, (GRID_SIZE, GRID_SIZE))
            pygame.draw.rect(screen, BOARD_BACKGROUND_COLOR, tail_rect)

    def reset(self):
        """Сброс змейки в начальное состояние"""
        center_x = SCREEN_WIDTH // 2
        center_y = SCREEN_HEIGHT // 2
        center_x = (center_x // GRID_SIZE) * GRID_SIZE
        center_y = (center_y // GRID_SIZE) * GRID_SIZE
        self.positions = [(center_x, center_y)]
        self.direction = RIGHT
        self.next_direction = None
        self.last = None

    def check_collision(self):
        """Проверка столкновения змейки с собой"""
        head_pos = self.get_head_position()
        return head_pos in self.positions[1:]


def handle_keys(snake_obj):
    """Обработка нажатий клавиш"""
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            pygame.quit()
            raise SystemExit
        elif event.type == pygame.KEYDOWN:
            if event.key == pygame.K_UP and snake_obj.direction != DOWN:
                snake_obj.next_direction = UP
            elif event.key == pygame.K_DOWN and snake_obj.direction != UP:
                snake_obj.next_direction = DOWN
            elif event.key == pygame.K_LEFT and snake_obj.direction != RIGHT:
                snake_obj.next_direction = LEFT
            elif event.key == pygame.K_RIGHT and snake_obj.direction != LEFT:
                snake_obj.next_direction = RIGHT


def main():
    """Основная функция"""
    pygame.init()
    snake = Snake()
    apple = Apple()

    while True:
        clock.tick(SPEED)

        handle_keys(snake)
        snake.move()

        head_x, head_y = snake.get_head_position()
        if (head_x < 0
                or head_x >= SCREEN_WIDTH
                or head_y < 0
                or head_y >= SCREEN_HEIGHT):
            snake.reset()
            apple = Apple()

        if snake.check_collision():
            snake.reset()
            apple = Apple()

        if snake.get_head_position() == apple.position:
            snake.grow()
            while True:
                apple = Apple()
                if apple.position not in snake.positions:
                    break

        screen.fill(BOARD_BACKGROUND_COLOR)
        apple.draw()
        snake.draw()
        pygame.display.update()


if __name__ == '__main__':
    main()
