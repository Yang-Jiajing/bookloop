package yjj.trade.yjjtradeos.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import yjj.trade.yjjtradeos.common.BusinessException;
import yjj.trade.yjjtradeos.common.ResultCode;
import yjj.trade.yjjtradeos.entity.Book;
import yjj.trade.yjjtradeos.entity.User;
import yjj.trade.yjjtradeos.mapper.BookMapper;
import yjj.trade.yjjtradeos.service.BookService;
import yjj.trade.yjjtradeos.service.UserService;

/**
 * 书籍Service实现类
 */
@Slf4j
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private final UserService userService;

    public BookServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Book publishBook(Book book) {
        // 处理字段映射：title -> bookName
        if (book.getTitle() != null && !book.getTitle().trim().isEmpty()) {
            book.setBookName(book.getTitle());
        }

        // 验证新旧程度字段（ENUM值）
        if (book.getCondition() != null) {
            String condition = book.getCondition();
            if (!condition.equals("NEW") && !condition.equals("GOOD") && !condition.equals("ACCEPTABLE")) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "书籍新旧程度必须是：NEW-全新，GOOD-良好，ACCEPTABLE-可接受");
            }
        } else {
            book.setCondition("GOOD"); // 默认良好
        }

        // 处理 publishDate 字段，如果是空字符串则设置为 null
        if (book.getPublishDate() != null && book.getPublishDate().trim().isEmpty()) {
            book.setPublishDate(null);
        }

        // 处理 detailImages 字段，确保是有效的 JSON 格式
        String detailImages = book.getDetailImages();
        if (detailImages != null && !detailImages.isEmpty()) {
            // 如果 detailImages 是多个 URL 用逗号分隔，转换为 JSON 数组
            if (detailImages.contains(",")) {
                String[] urls = detailImages.split(",");
                StringBuilder jsonBuilder = new StringBuilder("[");
                for (int i = 0; i < urls.length; i++) {
                    if (i > 0) {
                        jsonBuilder.append(",");
                    }
                    jsonBuilder.append("\"").append(urls[i].trim()).append("\"");
                }
                jsonBuilder.append("]");
                book.setDetailImages(jsonBuilder.toString());
            } else if (!detailImages.startsWith("[") && !detailImages.startsWith("\"")) {
                // 单个 URL 转换为 JSON 字符串格式
                book.setDetailImages("\"" + detailImages + "\"");
            }
        } else {
            book.setDetailImages(null);
        }

        // 设置默认值
        book.setStatus("AVAILABLE"); // 在售
        book.setViewCount(0);

        // 设置库存默认值
        if (book.getStock() == null || book.getStock() <= 0) {
            book.setStock(1); // 默认库存为1
        }

        // 获取卖家信息
        User seller = userService.getById(book.getSellerId());
        if (seller != null) {
            book.setSellerNickname(seller.getNickname());
            book.setSellerName(seller.getNickname());
            book.setSellerPhone(seller.getPhone());
        }

        // 保存书籍
        save(book);
        return book;
    }

    @Override
    public boolean updateBook(Book book) {
        Book existBook = getById(book.getId());
        if (existBook == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否是自己的书籍
        if (!existBook.getSellerId().equals(book.getSellerId())) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 处理字段映射：title -> bookName
        if (StringUtils.hasText(book.getTitle())) {
            book.setBookName(book.getTitle());
        }

        // 只更新允许修改的字段
        if (StringUtils.hasText(book.getBookName())) {
            existBook.setBookName(book.getBookName());
        }
        if (StringUtils.hasText(book.getAuthor())) {
            existBook.setAuthor(book.getAuthor());
        }
        if (StringUtils.hasText(book.getIsbn())) {
            existBook.setIsbn(book.getIsbn());
        }
        if (StringUtils.hasText(book.getPublisher())) {
            existBook.setPublisher(book.getPublisher());
        }
        if (StringUtils.hasText(book.getPublishDate())) {
            existBook.setPublishDate(book.getPublishDate());
        }
        if (book.getCategory() != null) {
            existBook.setCategory(book.getCategory());
        }
        if (book.getCondition() != null) {
            existBook.setCondition(book.getCondition());
        }
        if (book.getPrice() != null) {
            existBook.setPrice(book.getPrice());
        }
        if (book.getOriginalPrice() != null) {
            existBook.setOriginalPrice(book.getOriginalPrice());
        }
        if (StringUtils.hasText(book.getCoverImage())) {
            existBook.setCoverImage(book.getCoverImage());
        }
        if (StringUtils.hasText(book.getDetailImages())) {
            // 处理 detailImages 字段，确保是有效的 JSON 格式
            String detailImages = book.getDetailImages();
            if (detailImages.contains(",")) {
                String[] urls = detailImages.split(",");
                StringBuilder jsonBuilder = new StringBuilder("[");
                for (int i = 0; i < urls.length; i++) {
                    if (i > 0) {
                        jsonBuilder.append(",");
                    }
                    jsonBuilder.append("\"").append(urls[i].trim()).append("\"");
                }
                jsonBuilder.append("]");
                existBook.setDetailImages(jsonBuilder.toString());
            } else if (!detailImages.startsWith("[") && !detailImages.startsWith("\"")) {
                existBook.setDetailImages("\"" + detailImages + "\"");
            } else {
                existBook.setDetailImages(detailImages);
            }
        }
        if (StringUtils.hasText(book.getDescription())) {
            existBook.setDescription(book.getDescription());
        }
        if (book.getStock() != null) {
            existBook.setStock(book.getStock());
        }
        if (book.getTradeMethod() != null) {
            existBook.setTradeMethod(book.getTradeMethod());
        }

        return updateById(existBook);
    }

    @Override
    public boolean offShelfBook(Long bookId, Long userId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否是自己的书籍
        if (!book.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 已售出和已下架的书籍不能再次下架
        if ("SOLD".equals(book.getStatus())) {
            throw new BusinessException(ResultCode.BOOK_ALREADY_SOLD);
        }

        if ("OFF_SHELF".equals(book.getStatus())) {
            throw new BusinessException("书籍已经是下架状态");
        }

        book.setStatus("OFF_SHELF"); // 下架
        return updateById(book);
    }

    @Override
    public boolean onShelfBook(Long bookId, Long userId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否是自己的书籍
        if (!book.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 只有下架状态才能上架
        if (!"OFF_SHELF".equals(book.getStatus())) {
            throw new BusinessException("只有下架状态的书籍才能上架");
        }

        // 检查库存是否大于0
        int stock = book.getStock() != null ? book.getStock() : 0;
        if (stock <= 0) {
            throw new BusinessException("库存不足，无法上架。请先补货。");
        }

        book.setStatus("AVAILABLE"); // 上架
        return updateById(book);
    }

    @Override
    public IPage<Book> pageBooks(Integer page, Integer pageSize, String keyword, String category, java.util.List<Long> bookIds) {
        // 参数校验
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<Book> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        // 如果指定了bookIds，只查询这些ID的书籍
        if (bookIds != null && !bookIds.isEmpty()) {
            wrapper.in(Book::getId, bookIds);
        }

        // 显示所有状态的书籍（包括已售出的），不再只查询 AVAILABLE
        // 用户可以根据状态标签筛选

        // 关键词搜索（只有在没有指定bookIds时才应用关键词搜索）
        if (bookIds == null || bookIds.isEmpty()) {
            if (StringUtils.hasText(keyword)) {
                wrapper.and(w -> w.like(Book::getBookName, keyword)
                        .or()
                        .like(Book::getAuthor, keyword)
                        .or()
                        .like(Book::getIsbn, keyword));
            }

            // 分类筛选
            if (category != null && !category.trim().isEmpty()) {
                wrapper.eq(Book::getCategory, category);
            }
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Book::getCreateTime);

        IPage<Book> result = page(pageInfo, wrapper);

        // 处理字段映射：bookName -> title（返回给前端），并填充卖家信息
        if (result.getRecords() != null) {
            result.getRecords().forEach(book -> {
                if (book.getBookName() != null) {
                    book.setTitle(book.getBookName());
                }
                // 填充卖家信息
                if (book.getSellerId() != null) {
                    User seller = userService.getById(book.getSellerId());
                    if (seller != null) {
                        book.setSellerNickname(seller.getNickname());
                        book.setSellerName(seller.getNickname());
                        book.setSellerPhone(seller.getPhone());
                    }
                }
            });
        }

        return result;
    }

    @Override
    public Book getBookDetail(Long bookId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 处理字段映射：bookName -> title（返回给前端）
        if (book.getBookName() != null) {
            book.setTitle(book.getBookName());
        }

        // 获取卖家信息
        if (book.getSellerId() != null) {
            User seller = userService.getById(book.getSellerId());
            if (seller != null) {
                book.setSellerNickname(seller.getNickname());
                book.setSellerName(seller.getNickname());
                book.setSellerPhone(seller.getPhone());
                book.setSellerCreditScore(seller.getCreditScore());
            }
        }

        // 增加浏览次数
        increaseViewCount(bookId);

        return book;
    }

    @Override
    public boolean increaseViewCount(Long bookId) {
        Book book = getById(bookId);
        if (book != null) {
            book.setViewCount(book.getViewCount() + 1);
            return updateById(book);
        }
        return false;
    }

    @Override
    public IPage<Book> getMyBooks(Long userId, Integer page, Integer pageSize) {
        Page<Book> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getSellerId, userId);
        wrapper.orderByDesc(Book::getCreateTime);
        IPage<Book> result = page(pageInfo, wrapper);

        // 处理字段映射：bookName -> title（返回给前端），并填充卖家信息
        if (result.getRecords() != null) {
            result.getRecords().forEach(book -> {
                if (book.getBookName() != null) {
                    book.setTitle(book.getBookName());
                }
                // 填充卖家信息
                if (book.getSellerId() != null) {
                    User seller = userService.getById(book.getSellerId());
                    if (seller != null) {
                        book.setSellerNickname(seller.getNickname());
                        book.setSellerName(seller.getNickname());
                        book.setSellerPhone(seller.getPhone());
                    }
                }
            });
        }

        return result;
    }

    @Override
    public boolean restockBook(Long bookId, Long userId, Integer stock) {
        Book book = getById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否是自己的书籍
        if (!book.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 验证补货数量
        if (stock == null || stock <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "补货数量必须大于0");
        }

        // 如果当前是售罄或下架状态，改为在售状态
        if ("SOLD".equals(book.getStatus()) || "OFF_SHELF".equals(book.getStatus())) {
            book.setStatus("AVAILABLE");
        }

        // 增加库存数量
        if (book.getStock() == null) {
            book.setStock(stock);
        } else {
            book.setStock(book.getStock() + stock);
        }

        return updateById(book);
    }

    @Override
    public boolean deleteBook(Long bookId, Long userId) {
        Book book = getById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_EXIST);
        }

        // 检查是否是自己的书籍
        if (!book.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.BOOK_NOT_YOURS);
        }

        // 只有非售出状态的书籍才能删除
        if ("SOLD".equals(book.getStatus())) {
            throw new BusinessException(ResultCode.BOOK_ALREADY_SOLD, "已售出的书籍不能删除");
        }

        // 物理删除书籍
        return removeById(bookId);
    }
}
