package org.example.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.example.constant.JwtClaimsConstant;
import org.example.constant.MessageConstant;
import org.example.domain.dto.NoteDTO;
import org.example.domain.entity.Note;
import org.example.domain.entity.ReportVO;
import org.example.domain.entity.TbUser;
import org.example.domain.vo.LocationVO;
import org.example.domain.vo.NoteDetailVO;
import org.example.domain.vo.NoteVO;
import org.example.mapper.NoteMapper;
import org.example.mapper.TbUserMapper;
import org.example.result.PageResult;
import org.example.result.Result;
import org.example.service.INoteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.service.MinioService;
import org.example.util.ThreadLocalUtil;
import org.example.util.TypeConversionUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
@Service
public class NoteServiceImpl extends ServiceImpl<NoteMapper, Note> implements INoteService {


    @Autowired
    private MinioService minioService;

    @Autowired
    private NoteMapper noteMapper;


    @Override
    @CacheEvict(cacheNames = "userCache", allEntries = true)
    public Result<String> uploadCover(MultipartFile coverUrl) {
        if(coverUrl == null){
            return Result.error("图片为空,上传失败");
        }
        String url = minioService.uploadFile(coverUrl, "cover");

        return Result.success(url);
    }

    @Override
    public Result saveNote(Note note) {
        System.out.println("note: " + note);

        note.setPubTime(LocalDate.now());
        int insert = noteMapper.insert(note);
        if (insert == 1){
            return Result.success();
        }
        return Result.error();
    }

    @Override
    public Result<PageResult<NoteVO>> getDateList(NoteDTO noteDTO) {
        Page<Note> page = new Page<>(noteDTO.getPage(), noteDTO.getSize());
        Long userId = noteDTO.getUserId();
        LambdaUpdateWrapper <Note> queryWrapper = new LambdaUpdateWrapper<>();
        queryWrapper.eq(Note::getUserId, userId);
        queryWrapper.orderByDesc(Note::getPubTime);

        if(noteDTO.getKeyword() != null){
            queryWrapper.like(Note::getTitle, noteDTO.getKeyword());
        }

        if (noteDTO.getStartDate() != null && noteDTO.getEndDate() != null){
            queryWrapper.between(Note::getPubTime, noteDTO.getStartDate(), noteDTO.getEndDate());
        }

        if(noteDTO.getTypeId() != null){
            queryWrapper.eq(Note::getTypeId, noteDTO.getTypeId());
        }

        IPage<Note> notePage = noteMapper.selectPage(page, queryWrapper);
        if (notePage.getRecords().isEmpty()){
            return Result.success(MessageConstant.DATA_NOT_FOUND, new PageResult<>(0L, null));
        }

        List<NoteVO> noteVOList = notePage.getRecords().stream()
                .map(notelist -> {
                    NoteVO noteVO = new NoteVO();
                    BeanUtils.copyProperties(notelist, noteVO);
                    return noteVO;
                }).toList();

        return Result.success(new PageResult<>(notePage.getTotal(), noteVOList));
    }

    @Override
    public Result<NoteDetailVO> getDetail(Long id) {
        NoteDetailVO noteDetailVO = new NoteDetailVO();
        Note note = noteMapper.selectById(id);
        BeanUtils.copyProperties(note, noteDetailVO);
        return Result.success(noteDetailVO);
    }

    @Override
    public Result<List<ReportVO>> report(Long id) {
        LambdaQueryWrapper<Note> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(Note::getUserId, id);
        queryWrapper.select(Note::getNoteId, Note::getTypeId, Note::getPubTime);


        List<Note> noteList = noteMapper.selectList(queryWrapper);
        List<ReportVO> reportVOList = noteList.stream()
                .map(note -> {
                    ReportVO reportVO = new ReportVO();
                    BeanUtils.copyProperties(note, reportVO);
                    return reportVO;
                }).toList();

        return Result.success(reportVOList);
    }


    public Result<List<LocationVO>> getLocationList(Long userId) {
        LambdaQueryWrapper<Note> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.select(Note::getLng, Note::getLat).eq(Note::getUserId, userId);

        List<Note> noteList = noteMapper.selectList(queryWrapper);
        System.out.println("noteList: " + noteList);
        List<LocationVO> locationVOList = noteList.stream()
                .map(note -> {
                    LocationVO locationVO = new LocationVO();
                    locationVO.setLat(note.getLat());
                    locationVO.setLng(note.getLng());
                    return locationVO;
                }).toList();
        return Result.success(locationVOList);
    }

    @Override
    public Result updateNote(Note note) {
        int result = noteMapper.updateById(note);
        if (result == 1){
        return Result.success();
        }
        return Result.error();
    }

    @Override
    public Result delete(Long id) {
        int result = noteMapper.deleteById(id);
        if(result == 1){
            return Result.success();
        }
        return Result.error();
    }

}
