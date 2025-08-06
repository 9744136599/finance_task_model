package com.haers.finance.enums;



public enum MenuImg {
    ZERO(0,"https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/%E5%95%86%E5%AE%B6%E9%85%8D%E7%BD%AE.png","https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/merchantPeizhi_color.png"),
    ONE(1,"https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/%E6%8B%BE%E5%85%89%E7%95%99%E5%A3%B0%E5%9B%BE%E6%A0%871.png","https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/shiguangliusheng_Color.png"),
    TWO(2,"https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/%E7%9F%A5%E5%BF%83%E8%80%81%E5%8F%8B%E5%9B%BE%E6%A0%87.png","https://inkcool-obs-01.obs.cn-east-3.myhuaweicloud.com/twoDimensional_img/firend_color.png"),
    THREE(3,"","")
    ;
    private Integer code;
    private String img;
    private String clickImg;

    MenuImg(Integer code, String img,String clickImg) {
        this.code = code;
        this.img = img;
        this.clickImg = clickImg;
    }

    MenuImg() {
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getClickImg() {
        return clickImg;
    }

    public void setClickImg(String clickImg) {
        this.clickImg = clickImg;
    }

    public static String getByImg(int code) {
        for (MenuImg img : MenuImg.values()) {
            if (img.getCode() == code) {
                return img.getImg();
            }
        }
        return null;
    }

    public static String getByClickImg(int code) {
        for (MenuImg img : MenuImg.values()) {
            if (img.getCode() == code) {
                return img.getClickImg();
            }
        }
        return null;
    }
}
