package yjj.trade.yjjtradeos.service;
import yjj.trade.yjjtradeos.controller.BookInfoController.BookInfoDTO;

/**
 * 书籍信息服务接口
 */
public interface BookInfoService {

    /**
     * 根据 ISBN 查询书籍信息
     *
     * @param ISBN 国际标准书号
     * @return 书籍信息
     */
    BookInfoDTO getBookInfoByIsbn(String ISBN);

    /**
     * 根据书名和作者查询书籍信息
     *
     * @param title 书名
     * @param author 作者（可选）
     * @return 书籍信息
     */
    BookInfoDTO searchBookInfo(String title, String author);
}
