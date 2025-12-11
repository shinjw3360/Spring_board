package com.koreait.www.handler;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.koreait.www.domain.FileVO;
import com.koreait.www.repository.FileDAO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@EnableScheduling
@RequiredArgsConstructor
public class FileSweeper {
	// 매일 등록된 시간에 파일을 정리할거임 이걸 스케쥴러가 실행할거임
	// 화면상(db+화면) 에서는 삭제되었지만 실제 폴더에는 파일이 남아있기 때문에 제거할거임
	// cron 방식 : 초 분 시 일 월 요일 년도 (년도는 생략 가능)
	// cron="59 59 23 * * * : 매일 23시 59분 59초에 실행
	// db에서 오늘 날짜의 파일을 모두 가져올거임
	// 파일 리스트를 가져와서 폴더 안의 파일과 비교해서 없는 파일은 제거하고 싶음
	// DB에 존재하지 않는 파일은 삭제하고 싶음(폴더에서)
	// 여기서 모든처리 할거임
	// 나는 직접 db에 접근해서 파일리스트를 가져와야 함.
	private final FileDAO fdao;
	//파일 경로
	private final String DIR = "D:\\web_0826_shinjw\\_myProject\\_java\\_fileUpload\\";
	
	
	
	@Scheduled(cron = "00 52 12 * * *") //12시 34분 00초
	public void fileSweeper() {
		log.info(">>>fileSweeper Running Start!! : {}", LocalDateTime.now());
		
		// DB에 등록된 오늘 날짜의 파일 리스트를 가져오기
		LocalDate now = LocalDate.now();
		String today = now.toString();
		today = today.replace("-", File.separator);
		
		//select * from file where save_dir = today
		List<FileVO> dbList = fdao.getTodayFileList(today);
		log.info(">>>dblist>>{}", dbList);
		
		//FILEvo 객체를 string 객체로 (uuid_fileName, uuid_th_fileName) 로 해서 리스트에 담기
		List<String> currFiles = new ArrayList<String>();
		for(FileVO fvo : dbList) {
			String fileName = today+File.separator+fvo.getUuid()+"_"+fvo.getFileName();
			currFiles.add(DIR+fileName);
			
			//이미지면 섬네일도 추가
			if(fvo.getFileType() ==1) {
				String thfileName = today+File.separator+fvo.getUuid()+"_th_"+fvo.getFileName();
				currFiles.add(DIR+thfileName);
			}
		}
		log.info(">>> 찍혀라 :: {}", currFiles);
		
		//경로기반 저장되어진 파일 검색
		//D:\web_0826_shinjw\_myProject\_java\_fileUpload\2025\12\11\
		
		File dir = Paths.get(DIR+today).toFile();
		
		//listFiles()에 경로안에 있는 파일 배열로 리턴
		File[] allFileObject = dir.listFiles();
		
		//실제 저장되어 있는 파일 목록과, db에 존재하는 파일 리스트와 비교하여 db에 없는 파일 삭제
		for(File file : allFileObject) {
			String storedFileName = file.toPath().toString();
			if(!currFiles.contains(storedFileName)) {
				file.delete(); //존재하지 않는다면 삭제
				log.info("지워진 파일 : ", storedFileName);
			}
			
		}
		
		log.info(">>>fileSweeper Running End!! : {}", LocalDateTime.now());
	}
	
	
	
}
