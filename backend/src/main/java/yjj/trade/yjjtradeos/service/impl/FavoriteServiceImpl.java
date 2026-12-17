package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.Favorite;
import yjj.trade.yjjtradeos.mapper.FavoriteMapper;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.FavoriteService;

import java.util.List;

/**
 * 收藏Service实现类
 */
@Slf4j
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final BookService bookService;

    @Autowired
    public FavoriteServiceImpl(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addFavorite(Favorite favorite) {
        // 检查书籍是否存在
        Book book = bookService.getById(favorite.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否已收藏
        if (isFavorited(favorite.getBookId(), favorite.getUserId())) {
            throw new BusinessException(ResultCode.REVIEW_ALREADY_EXIST);
        }

        return save(favorite);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFavorite(Long bookId, Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getBookId, bookId);
        wrapper.eq(Favorite::getUserId, userId);
        return remove(wrapper);
    }

    @Override
    public IPage<Favorite> getFavoriteList(Long userId, Integer page, Integer pageSize) {
        // 使用 MyBatis Plus 通用方法分页查询
        Page<Favorite> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .orderByDesc(Favorite::getCreateTime);

        IPage<Favorite> favoritePage = page(pageParam, wrapper);

        // 批量查询书籍信息
        List<Long> bookIds = favoritePage.getRecords().stream()
                .map(Favorite::getBookId)
                .distinct()
                .collect(java.util.stream.Collectors.toList());

        if (!bookIds.isEmpty()) {
            List<Book> books = bookService.listByIds(bookIds);
            java.util.Map<Long, Book> bookMap = books.stream()
                    .collect(java.util.stream.Collectors.toMap(Book::getId, book -> book));

            // 填充书籍信息
            for (Favorite favorite : favoritePage.getRecords()) {
                Book book = bookMap.get(favorite.getBookId());
                if (book != null) {
                    favorite.setBookName(book.getTitle());
                    favorite.setBookCover(book.getCoverImage());
                    favorite.setSellerId(book.getSellerId());
                    // 注意：sellerNickname 需要从 User 表获取，这里暂时不处理
                }
            }
        }

        return favoritePage;
    }

    @Override
    public boolean isFavorited(Long bookId, Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getBookId, bookId);
        wrapper.eq(Favorite::getUserId, userId);
        return count(wrapper) > 0;
    }
}
