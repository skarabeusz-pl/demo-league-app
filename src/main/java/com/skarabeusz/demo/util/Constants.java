package com.skarabeusz.demo.util;

public class Constants {
    
    // Session attributes
    public static final String SESSION_USER = "loggedInUser";
    
    // Redirect paths
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String REDIRECT_MAIN = "redirect:/main";
    public static final String REDIRECT_REGISTER = "redirect:/register";
    public static final String REDIRECT_PROFILE = "redirect:/profile";
    public static final String REDIRECT_PROFILE_EDIT = "redirect:/profile/edit";
    public static final String REDIRECT_MY_TEAM = "redirect:/my-team";
    public static final String REDIRECT_MY_TEAM_CREATE = "redirect:/my-team/create";
    public static final String REDIRECT_MY_TEAM_JOIN = "redirect:/my-team/join";
    public static final String REDIRECT_ADMIN_TEAMS = "redirect:/admin/teams/";
    public static final String REDIRECT_ADMIN_TEAMS_PENDING = "redirect:/admin/teams/pending";
    public static final String REDIRECT_ADMIN_TEAMS_ACTIVE = "redirect:/admin/teams/active";
    public static final String REDIRECT_ADMIN_TEAMS_BANNED = "redirect:/admin/teams/banned";
    public static final String REDIRECT_ADMIN_TEAMS_REJECTED = "redirect:/admin/teams/rejected";
    public static final String REDIRECT_ADMIN_USERS = "redirect:/admin/users";
    public static final String REDIRECT_ADMIN_USER_DETAIL = "redirect:/admin/users/";
    
    // View names
    public static final String VIEW_LOGIN = "login";
    public static final String VIEW_REGISTER = "register";
    public static final String VIEW_MY_TEAM = "my-team";
    public static final String VIEW_PROFILE = "profile";
    public static final String VIEW_EDIT_PROFILE = "edit-profile";
    public static final String VIEW_ADMIN_DASHBOARD = "admin/dashboard";
    public static final String VIEW_ADMIN_USERS = "admin/users";
    public static final String VIEW_ADMIN_USER_DETAIL = "admin/user-detail";
    public static final String VIEW_ADMIN_TEAMS = "admin/teams";
    
    // Template paths
    public static final String PATH_EDIT = "/edit";
    
    // Model attributes
    public static final String ATTR_ACTIVE_PAGE = "activePage";
    public static final String ATTR_SUCCESS = "success";
    public static final String ATTR_ERROR = "error";
    public static final String ATTR_TEAMS = "teams";
    public static final String ATTR_ADMIN_PAGE = "admin";
    
    // Flash attributes
    public static final String FLASH_SUCCESS_MESSAGE = "successMessage";
    public static final String FLASH_ERROR_MESSAGE = "errorMessage";
    
    // Validation constants
    public static final int MIN_SHIRT_NUMBER = 1;
    public static final int MAX_SHIRT_NUMBER = 99;
    public static final int DEFAULT_SHIRT_NUMBER = 0;
    public static final String FILE_SIZE_DISPLAY = "4MB";
    
    // Error messages
    public static final String MSG_TEAM_NOT_FOUND = "Team not found";
    public static final String MSG_JOIN_REQUEST_NOT_FOUND = "Join request not found";
    public static final String MSG_NOT_MEMBER = "You are not a member of this team";
    public static final String MSG_USER_NOT_FOUND = "User not found";
    public static final String MSG_ACCESS_DENIED = "Access denied.";
    public static final String MSG_ACCESS_DENIED_ADMIN = "Access denied. Admin privileges required.";
    
    private Constants() {
        // Private constructor to prevent instantiation
    }
}
