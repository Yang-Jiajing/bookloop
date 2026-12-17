package yjj.trade.yjjtradeos.service;
/**
 * 聚合数据图书服务接口
 */
public interface JuHeBookService {

    /**
     * 根据ISBN查询书名（从聚合数据API）
     *
     * @param isbn ISBN号
     * @return 书名，如果查询失败返回null
     */
    String getBookTitleByIsbn(String isbn);
}
