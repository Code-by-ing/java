package org.example.service;

import org.example.domain.dto.NoteDTO;
import org.example.domain.entity.Note;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.domain.entity.ReportVO;
import org.example.domain.vo.LocationVO;
import org.example.domain.vo.NoteDetailVO;
import org.example.domain.vo.NoteVO;
import org.example.result.PageResult;
import org.example.result.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
public interface INoteService extends IService<Note> {

    Result uploadCover(MultipartFile cover);

    Result saveNote(Note note);

    Result<PageResult<NoteVO>> getDateList(NoteDTO noteDTO);

    Result<NoteDetailVO> getDetail(Long id);

    Result<List<ReportVO>> report(Long id);

    Result<List<LocationVO>> getLocationList(Long userId);

    Result updateNote(Note note);

    Result delete(Long id);
}
