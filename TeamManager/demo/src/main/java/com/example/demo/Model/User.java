/*
 * @Description: Model:User,Attribute:userid,username,password.
 * @Version: 
 * @Autor: Zhangchunhao
 * @Date: 2022-04-06 21:26:30
 * @LastEditors: Zhanchunhao
 * @LastEditTime: 2022-04-23 22:29:54
 */

package com.example.demo.Model;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class User  {
    private int userid;
    private String password;
    private String username;
}
