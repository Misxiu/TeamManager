/*
 * @Description:
 * @Version:
 * @Autor: Zhangchunhao
 * @Date: 2022-04-13 17:55:09
 * @LastEditors: Zhanchunhao
 * @LastEditTime: 2022-05-04 18:21:04
 */
package com.example.demo.Service.implement;

import com.alibaba.fastjson.JSON;
import com.example.demo.Dao.UserMapper;
import com.example.demo.Model.User;
import com.example.demo.Msg.Msg;
import com.example.demo.RedisOperator;
import com.example.demo.Service.interfaces.SignService;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class SignServiceImpl implements SignService {
    private final org.slf4j.Logger logger = LoggerFactory.getLogger(SignServiceImpl.class);
    private static Map<String, HttpSession> userloginMap = new HashMap<>();
    @Autowired
    UserMapper usermapper;

    @Autowired
    RedisOperator redisOperator;
    private Msg msg;

    @Override
    public Msg signinHandleService(HttpServletRequest request) throws IOException {
        String username = new String((request.getParameter("username")).getBytes("ISO-8859-1"), "UTF-8");
        String password = new String((request.getParameter("password")).getBytes("ISO-8859-1"), "UTF-8");
        User user;

        if (redisOperator.exist(username)) {
            String userobj = redisOperator.get(username);
            user = JSON.parseObject(userobj, User.class);
            return auth(user, username, password, request);
        }

        List<User> userList = usermapper.getUserList();
        try {
            user =
                    userList
                            .stream()
                            .filter(usertmp -> usertmp.getUsername().equals(username))
                            .findAny()
                            .get();
        } catch (NoSuchElementException e) {
            user = null;
        }

        return auth(user, username, password, request);
    }

    @Override
    public Msg signupHandleService(HttpServletRequest request) throws IOException {
        List<User> userList = usermapper.getUserList();

        String username = new String((request.getParameter("username")).getBytes("ISO-8859-1"), "UTF-8");
        String password = new String((request.getParameter("password")).getBytes("ISO-8859-1"), "UTF-8");

        int userid = 0;
        boolean id_increment_flg = true;
        for (var user : userList) {
            if (id_increment_flg) {
                userid++;
                if (user.getUserid() != userid)
                    id_increment_flg = false;

            }
            if (user.getUsername().equals(username)) {
                logger.info(username + " already exists");
                msg = Msg.USERNAME_EXIST;
                return msg;
            }
        }
        if (id_increment_flg)
            userid++;
        User user = new User();
        user.setUserid(userid).setUsername(username).setPassword(password);
        int ret = usermapper.insertUser(user);
        assert (ret > 0);
        msg = Msg.SIGNUP_SUCC;
        redisOperator.set(username, JSON.toJSONString(user), 30);
        return msg;
    }

    private Msg auth(User user, String username, String password, HttpServletRequest request) {
        if (user == null) return Msg.USERNAME_NOEXIST;
        else {
            if (user.getPassword().equals(password)) {
                /*
                if (redisOperator.exist(username + "session")) {
                    JSON.parseObject(redisOperator.get(username + "session"), HttpSession.class).invalidate();
                }
                redisOperator.set(username + "session", JSON.toJSONString(request.getSession()), 600);*/

                if (!userloginMap.isEmpty()) {
                    if (userloginMap.containsKey(username)) {
                        userloginMap.get(username).invalidate();
                    }
                }
                userloginMap.put(username, request.getSession());
                request.getSession().setAttribute("user", user);
                return Msg.SIGNIN_SUCC;
            } else return Msg.PASSWORD_WRONG;
        }
    }
}
