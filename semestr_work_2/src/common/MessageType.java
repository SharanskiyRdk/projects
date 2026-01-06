package common;

public enum MessageType {
    // Клиент -> Сервер
    JOIN,
    READY,
    DRAW_DATA,
    JUDGE_SCORE,
    CHAT_MESSAGE,
    ARTIST_CHAT,

    // Сервер -> Клиент
    WELCOME,
    STAGE_END,
    JUDGE_INFO,
    LOBBY_INFO,
    ASSIGN_ROLE,
    GAME_START,
    STAGE_START,
    THEME_ASSIGNMENT,
    JUDGE_WAITING,
    FINAL_IMAGE,
    GAME_END,
    PLAYER_LIST,
    TIMER_UPDATE,
    STATUS_UPDATE,
    PLAYER_STATS,
    RESET_READY,
    SUBMIT_SCORE,
    ERROR
}