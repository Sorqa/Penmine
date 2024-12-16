package com.test;

import com.test.users.CustomOAuth2UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.sql.DataSource;

@Slf4j
@Configuration
@EnableWebSecurity
public class JdbcSecurityConfig {
    @Autowired
    DataSource dataSource;    // JDBC Authentication에 필요함
    @Autowired
    CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public BCryptPasswordEncoder  passwordEncoder() {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        log.info("smith->" + enc.encode("smith")); // ROLE_ADMIN
        log.info("blake->" + enc.encode("blake")); // ROLE_USER
        log.info("jones->" + enc.encode("jones")); // ROLE_GUEST
        log.info("리라->" + enc.encode("abc123ABC!@#")); // ROLE_USER
        return enc;
    }

    public JdbcSecurityConfig(CustomOAuth2UserService customOAuth2UserService) {
        this.customOAuth2UserService = customOAuth2UserService;
    }

    //Enable jdbc authentication
    @Autowired
    public void configAuthentication(AuthenticationManagerBuilder auth) throws Exception {
        log.info("데이터소스 설정");
        auth.jdbcAuthentication().dataSource(dataSource)
                .usersByUsernameQuery(
                        "SELECT userid, password, enabled FROM users WHERE userid=?")
                .authoritiesByUsernameQuery(
                        "SELECT u.userid, a.authority FROM authorities a " +
                                "JOIN users u ON a.userno = u.userno WHERE u.userid=?");
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/resources/**", "/ignore2");
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("접근제한 설정");
        http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/resources/**", "/img/**", "/image/cover/*","/css/*","/js/*","/font/*","/document/*","/tmp/*").permitAll()  // 정적 리소스 접근 허용
                        .requestMatchers("/", "/novel/list", "/novel/detail/*",
                                "/novel/comments/*","/novel/reply/*", "/index", "/join", "/novel/display", "/index/denied", "/logout", "/ws/chat",  "/ws/in", "/board/display", "/board/deleteImg", "/board/freelist/page/*", "/board/detail/*", "/board/replylist/page/*", "/board/list/*", "/board/liked/*","/loginSession","/board/best/page/*","board/search/*", "board/list/*",
                                "/login","/login/*","/login/**","/oauth2/**","/login/oauth2/code/*",
                                "/findid","/findpw", "/scanNameAndEmail","/mail/test/*/*","/verifyAuthCode",
                                "/findpwForm","/scanID","/mail/testpw/*/*","/updatepwdByID","/novel/sortEpisodes",
                                "/novel/category","novel/list/genre","/novel/order","/message/getNoReadMsg/*",
                                "/novel/result","/novel/finishbook","/novel/bestbook","novel/search","novel/searchY","/novel/searchFilter","/novel/searchFilterY",
                                "/adult/*","/novel/endlist","/novel/redatelist","/ws/chat", "/ws/**","/novel/keyword","/novel/keyword/**","/novel/poplus","/novel/saveOrGo/**","/novel/anotherNovels","index/viewtest/*","/taste/**","/novel/getNovels","/novel/getNovelPreview","/index/removeall").permitAll()
                        .requestMatchers("/novel/nvup", "/novel/epup/*","/ws/**", "/novel/comment", "novel/epup", "/novel/addReply", "/novel/myNovelList", "/novel/like", "/novel/nvedit/*", "/novel/nvedit", "/novel/delComment", "/novel/likeEp", "/novel/subscribeNovel", "/profile/*","/pp/*",
                                "/novel/epedit/*", "/novel/epedit", "/novel/deleteImg", "/novel/imgs","/board/postForm","/board/uppost", "/board/updateForm/*", "/board/update/*",
                                "/board/deletepost/*", "/board/write", "/board/imgs", "board/deletcoment/*",
                                "/novel/episode/*","/novel/setting","/novel/saveRating","/message/send","/message/write","/message/storage/*","/message/sentMsg","/message/receivedMsg","/message/*","/message/files/download/**","/message/read/*","/message/readAll","/bookmark","/getBookMark","/deleteBookMark", "/pp/**", "/adult/**","/updateAdult","/novel/insertPuchases","/index/getfunctions","/novel/puchasedList","/novel/myCommentList","/index/functionDetails","/index/functionDetailsPage"

                               ).hasAnyRole("USER", "ADMIN", "MASTER")
                        .anyRequest().denyAll()  // 위의 설정 이외의 모든 요청은 거부한다
                )
                .csrf(csrfConf -> csrfConf.disable())
                .formLogin(loginConf -> loginConf
                        .loginPage("/loginForm")
                        .loginProcessingUrl("/doLogin")
                        .failureUrl("/loginForm?error=T")
                        .defaultSuccessUrl("/loginSession", true)
                        .usernameParameter("id")
                        .passwordParameter("pw")
                        .permitAll()
                )
                .logout(logoutConf -> logoutConf
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                        .logoutSuccessUrl("/loginForm?logout=T")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(authorizationEndpoint ->
                                authorizationEndpoint.baseUri("/oauth2/authorization")
                        )
                        .redirectionEndpoint(redirection ->
                                redirection.baseUri("/login/oauth2/code/*")
                        )
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .successHandler((request, response, authentication) -> {
                            response.sendRedirect("/index"); // 성공 후 리다이렉트할 URI
                        })
                        .failureUrl("/login?error=true")
                )
                .exceptionHandling(exConf -> exConf
                        .accessDeniedPage("/index/denied")
                );

        return http.build();
    }

    // 메모리 기반 인증을 위한 메소드 제거함
}