package board.vo;

import java.sql.Timestamp;

import javax.validation.constraints.NotBlank;




public class BoardVO {

	private int boardId;

	@NotBlank(message = "제목을 입력해 주세요.")
	private String title;
	private int view ;
	private String content ;
	private Timestamp createTimestamp;
	public int getBoardId() {
		return boardId;
	}
	public void setBoardId(int boardId) {
		this.boardId = boardId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public int getView() {
		return view;
	}
	public void setView(int view) {
		this.view = view;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public Timestamp getCreateTimestamp() {
		return createTimestamp;
	}
	public void setCreateTimestamp(Timestamp createTimestamp) {
		this.createTimestamp = createTimestamp;
	}
	
}
