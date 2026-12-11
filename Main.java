import java.time.DateTimeException;
import java.time.LocalDate;

import java.util.Scanner;
import java.util.Vector;

import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;//이상하면 지우기



class Book{
    int date, n;// 매 입력마다 날짜를 입력하는데 그 날짜를 받을 변수, 책의 권수
    String title;//책제목
    
    // 처음 등록할 때 받은 값들을 객체에 저장한다.
    Book(int date, int n, String title){//생성자에서 모든 변수를 초기화한다.
        this.date= date;
        this.n=n;//n은 현 보유 중인 권수이므로 주의해야 한다. 예를 들어서 보유중인 모든 권수는 현보유 벡터의 n값과 대출 중인 벡터의 n값을 더해야 한다.
        
        this.title=title;
    }
}

class BorrowedBook extends Book{// 대출중인 책 클래스
    int userId; //아이디
    
    
    BorrowedBook(int date, int n, String title, int userId){//생성자로 모든 변수 초기화
        super(date, n, title);//이 클래스에서 n은 대출 중인 권수만을 의미함
        this.userId=userId;
    }
}


class BookManager{// 보유 중인 책과, 대출 중인 책 관리 클래스
    Vector<Book> bookStatus = new Vector<Book>(); //모든 책 관리 벡터
    Vector<BorrowedBook> borrowed = new Vector<BorrowedBook>();// 대출 중인 책만 따로 관리하는 벡터
    
    
    static final int LOAN_DAYS=14;// 대출 기한 static으로 지정.
    
    // b에는 이번에 입력한 등록일, 추가 권수, 제목이 들어 있다.
    void addBook(Book b){// 하는 것: 보유책벡터에 없는 책이라면 벡터에 추가/ 있는 책이라면 추가하는 개수만큼 더한다.
        // 같은 제목이 있으면 최초 등록일을 보존하고 권수만 더한다.
        Book book=findBook(b.title);
        if(book!=null){//보유책 벡터에 존재한다면
            // 등록한 권수만큼 대출 가능한 재고가 늘어난다.
            
            book.n+=b.n;// 최종 추가는 현 대출 가능 벡터에만 더한다.
        }
        else{// 존재하지 않는 책
            bookStatus.add(b);// 벡터에 더한다.
        }
        // 기존 책의 추가 등록과 새 책 등록 모두 이 지점에서 성공한다.
        System.out.println("도서를 등록했습니다.");
    }
    
    Book findBook(String title){//보유 중인 책 벡터에서 탐색
        Iterator<Book> it=bookStatus.iterator();//이터레이터로 보유 중책인 큐 탐색
        
        while(it.hasNext()){
            Book book=it.next();
            
            if(book.title.equals(title))
                return book;
        }
        // 목록 끝까지 제목을 못 찾았으면 null을 돌려준다.
        return null;
    }
    
    boolean isExist(String title){// 차후 생략 가능 finBook만으로도 이 역할 수행 가능
        //아마 필요 없을 걸로 생각됨
        return findBook(title)!=null;
    }
    
    // 성공 시에는 제목을, 실패 시에는 null을 돌려주는 기존 반환 형식을 유지한다.
    String deleteBook(String title, int n){
        // 삭제할 제목이 목록에 있는지 확인한다.
        Book book=findBook(title);
        if(book==null){//존재하지 않는 경우
            // 등록된 제목이 없으면 재고를 변경할 수 없다.
            System.out.println("존재하지 않는 책입니다.");
            // 제목이 없을 때에는 폐기 결과도 없다.
            return null;
        }
        // 대출 중인 권수는 폐기 대상에서 제외한다.
        if(book.n==0){//보유 중인 책 벡터에 수량이 0인 경우. 대출 중인 책 있으면 따로 알려준다.
            System.out.print("폐기할 수 있는 재고가 없습니다.");
            
            int total=0;
            for(BorrowedBook loan : borrowed){//대출 중인 책 살핀다.
                if(loan.title.equals(title))
                    total+=loan.n;//얘도 누적한다.
            }
            
            if(total==0)//대출벡터에도 없는 경우
                System.out.println();
            else //대출벡터에는 있는 경우
                System.out.println("현재 책이 대출 중입니다. 나중에 다시 시도해 주세요");
            
            // 현재 재고가 0이면 실제로 폐기한 책도 없다.
            return null;
        }
        // 요청이 재고보다 많으면 현재 남아 있는 재고만 폐기한다.
        int removed=Math.min(n, book.n);// 상황: 재고는 존재. 경우: 요청과 재고의 대소
        book.n-=removed;
        // 대출 기록이 남아 있으면 나중에 반납받을 항목을 보존한다.
        if(book.n==0){
            // 재고가 전부 사라졌을 때만 같은 제목의 대출 기록을 확인한다.
            boolean hasLoan=false;
            for(BorrowedBook loan : borrowed){
                // 같은 제목을 하나라도 찾으면 검사할 필요가 없으므로 멈춘다.
                if(loan.title.equals(title)){
                    hasLoan=true;
                    // 한 건만 있어도 나중에 반납받을 항목을 남긴다.
                    break;
                }
            }
            // 대출 기록도 없을 때 제목 항목을 목록에서 삭제한다.
            if(!hasLoan)
                bookStatus.remove(book);
        }
        
        if(n>removed)//총 보유량이 처리하고자 하는 양보다 큰 경우
            System.out.println("재고보다 "+(n-removed)+"권 더 요청해 재고만 전량 폐기했습니다.");
        
        else if(book.n==0)//보유량은 0이 된 경우
            System.out.println("현재 재고를 전량 폐기했습니다.");
        
        else//보유량에도 권수가 남은 경우
            System.out.println("남은 권수: "+book.n+"권");
        // 일부만 폐기했어도 성공한 제목을 돌려준다.
        return title;
    }
    
    // Book과 이를 상속한 BorrowedBook은 같은 방식으로 날짜를 비교한다.
    // T를 사용해 벡터에서 꺼낸 객체를 같은 자료형으로 다시 넣는다.
    <T extends Book> void sortBooksByDate(Vector<T> books){
        // i 앞은 배치가 끝났으므로 i부터 마지막 항목까지만 비교한다.
        // 마지막 한 자리는 앞의 항목을 다 배치하면 자동으로 정해진다.
        for(int i=0;i<books.size()-1;i++){
            // 아직 비교하지 않았으므로 구간의 첫 항목을 최솟값 후보로 둔다.
            int minIndex=i;
            // 남은 구간에서 날짜가 가장 이른 항목의 위치를 찾는다.
            for(int j=i+1;j<books.size();j++){
                // 날짜가 같으면 먼저 나타난 후보를 유지한다.
                if(books.get(j).date<books.get(minIndex).date)
                    minIndex=j;
            }
            // 뽑은 항목을 앞에 삽입하면 같은 날짜의 기존 순서도 유지된다.
            if(minIndex!=i){
                T earliest=books.remove(minIndex);
                // 벡터의 i 위치에 끼워 넣으면 사이의 항목은 오른쪽으로 밀린다.
                books.add(i, earliest);
            }
        }
    }
    
    // 책 전체를 날짜순으로 살펴보는 메뉴에서 호출한다.
    void printBook(){// 대출 가능한 책 목록 날짜 오름차순 출력
        // 날짜가 YYYYMMDD 형식이면 정수 크기 순서가 실제 날짜 순서다.
        sortBooksByDate(bookStatus);//날짜 기준으로 오름차순
        // 정렬이 끝난 목록을 앞에서부터 순회한다.
        Iterator<Book> it=bookStatus.iterator();
        // 등록일이 빠른 도서부터 대출 가능 권수를 표시한다.
        while(it.hasNext()){
            Book book=it.next();
            // 재고가 0인 도서도 등록 항목이 남아 있으면 확인할 수 있다.
            System.out.println("제목: "+book.title+", 권수: "+book.n+", 최초 등록일: "+book.date);
        }
    }
    
    // 여러 날에 빌린 동일한 책을 서로 다른 기록으로 찾을 수 있다.
    BorrowedBook findBorrowedBook(int userId, String title, int date){// 매개변수 안의 요소들이 모두 같아야 검색 가능
        // 회원, 제목, 대출일이 모두 일치해야 같은 대출 기록으로 본다.
        for(BorrowedBook loan : borrowed){
            if(loan.userId==userId && loan.title.equals(title) && loan.date==date)
                // 일치한 기록의 잔량을 대출·반납 메서드에서 수정한다.
                return loan;
        }
        // 일치하는 대출 기록이 없으면 null을 반환한다.
        return null;
    }
    
    
    //대출하고자 하는 경우
    // user는 ID와 비밀번호 확인을 마친 회원 객체다.
    void addBorrowedBook(User user, String title, int n, int date){// 대출 가능 개수 및 대출중 개수 조정.//
        // 대출 가능한 책과 권수를 먼저 확인한다.
        Book book=findBook(title);//보유벡터에서 존재하는지 확인
        if(book==null || book.n<n){//존재하지 않는 경우와, 재고가 부족한 경우
            /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            if(book.n<n)//재고가 부족한 경우
                // 재고가 부족하면 두 목록을 수정하지 않고 끝낸다.
                System.out.println("대출 가능한 권수가 부족합니다.");
            else if(book==null)
                ;
            //재고가 없는 경우////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            // 재고가 없으면 대출 기록도 만들지 않는다.
            return;
            
        }
        // 가입일과 책의 최초 등록일 이후에만 대출이 가능하다.
        
        //굳이 필요한지 차후 판단 필요/////////////////////////////////////////////////////////////////
        if(date<user.date || date<book.date){
            System.out.println("대출일은 가입일과 도서 등록일보다 빠를 수 없습니다. 날짜를 잘못 입력하셨습니다.");
            // 가입 전 또는 도서 등록 전 날짜를 사용한 요청을 중단한다.
            return;
        }
        // 같은 회원이 같은 날 같은 책을 빌렸을 경우
        BorrowedBook loan=findBorrowedBook(user.id, title, date);
        if(loan==null)
            borrowed.add(new BorrowedBook(date, n, title, user.id));// 첫 대출이면 책 정보에 회원 ID를 붙여 새 기록을 만든다.
        else
            loan.n+=n; // 같은 기록이 있으면 미반납 권수만 늘린다.
        // 대출 기록에 넣은 권수만큼 대출 가능 재고를 감소시킨다.
        book.n-=n;
        
        System.out.println("대출 완료. 반납 기한: "+dueDate(date));// 대출일을 기준으로 계산한 기한을 바로 보여 준다.
        
        
    }
    
    // borrowedDate는 기록을 찾는 값이고 returnDate는 연체를 판정하는 값이다.
    void returnBook(User user, String title, int borrowedDate, int n, int returnDate){//빌렸던 날짜 또한 입력받아야 한다.
        BorrowedBook loan=findBorrowedBook(user.id, title, borrowedDate);
        if(loan==null || loan.n<n){
            // 기록이 없거나 반납 권수가 대출 잔량보다 많으면 실패한다.
            System.out.println("대출 기록이 없거나 반납할 권수가 대출 권수보다 많습니다.");
            // 검증을 마칠 때까지 재고와 미반납 권수를 그대로 둔다.
            return;
        }
        if(returnDate<borrowedDate){  // 대출일보다 빠른 날짜로는 반납할 수 없다.
            System.out.println("반납일은 대출일보다 빠를 수 없습니다. 잘못된 입력입니다.");
            // 대출과 반납의 시간 순서가 맞는 경우에만 아래로 진행한다.
            return;
        }
        Book book=findBook(title); // 반납한 권수를 재고에 되돌리고 대출 기록의 잔량을 줄인다.
        // 대출 중에 재고가 전부 폐기됐어도 이 제목의 항목은 남아 있다.
        book.n+=n;//반납한 만큼 추가
        // 일부만 반납한 경우 이 기록에 나머지 권수가 남는다.
        loan.n-=n;//반납한만큼 뺀다.
        
        if(loan.n==0)// 만약 해당 항목의 책에 대해 모두 반납시
            borrowed.remove(loan);//대출 벡터에서 지운다.
        
        // 기한 당일까지는 정상 반납이고 그다음 날부터 연체다.
        LocalDate due=dueDate(borrowedDate);
        boolean overdue=Main.toDate(returnDate).isAfter(due);
        // 날짜 계산 결과를 반납 처리 메시지에 표시한다.
        System.out.println("반납 완료. 반납 기한: "+due+", "+(overdue ? "연체 반납" : "정상 반납"));
    }
    
    // 이 목록에는 현재 반납되지 않은 기록만 들어 있다.
    void printBorrowedBook(int date){
        // 입력한 조회일 기준으로 각 대출이 연체인지 확인한다.
        LocalDate checkDate=Main.toDate(date);
        // 같은 선택 정렬로 미반납 목록을 대출일 오름차순으로 배치한다.
        sortBooksByDate(borrowed);
        // 조회일보다 뒤에 시작한 대출은 해당 날짜에 표시하지 않는다.
        for(BorrowedBook loan : borrowed){
            if(loan.date>date)
                continue;
            // 대출일 순서대로 현재 미반납 권수와 반납 기한을 보여 준다.
            LocalDate due=dueDate(loan.date);
            // 기한과 같은 날에는 isAfter가 false를 반환한다.
            String status=checkDate.isAfter(due) ? "연체" : "대출 중";
            // 조회 목록에는 반납 가능한 마지막 날도 함께 표시한다.
            System.out.println("회원 ID: "+loan.userId+", 제목: "+loan.title+", 미반납 권수: "+loan.n
                    +", 대출일: "+loan.date+", 반납 기한: "+due+", 상태: "+status);
        }
    }
    
    LocalDate dueDate(int date){// 날짜를 변환한 뒤 일수를 더하면 월말과 윤년을 자동으로 처리한다.
        // 날짜를 정수로 보관해도 일수 덧셈은 LocalDate에서 수행한다.
        return Main.toDate(date).plusDays(LOAN_DAYS);
    }
}

class User{
    String name;
    int id, password;//로그인 시 사용할 아이디와 비번
    
    int date;//가입일
    
    // 날짜를 첫 매개변수로 받는 순서도 Book 생성자와 같다.
    User(int date, int id, int password, String name){//생성자로 전 변수 초기화
        this.date=date;
        this.id=id;
        this.password=password;
        this.name=name;
    }
}

// 회원 등록과 검색에 필요한 메서드를 User 객체와 분리한다.
class UserManager{
    // BookManager가 책을 보관하는 방식과 같이 회원도 Vector에 보관한다.
    Vector<User> userStatus=new Vector<User>();
    
    
    void addUser(User user){
        // BookManager가 제목을 찾는 것처럼 회원 ID를 찾는다.
        if(findUser(user.id)!=null){
            System.out.println("이미 등록된 회원 ID입니다.");
            // 중복이면 기존 회원의 정보도 그대로 둔다.
            return;
        }
        // 등록된 ID가 없다면 새 회원을 목록에 추가.
        userStatus.add(user);
        System.out.println("회원을 등록했습니다.");
    }
    
    User findUser(int id){
        Iterator<User> it=userStatus.iterator();//이터레이터 순회 방식
        while(it.hasNext()){
            User user=it.next();
            if(user.id==id)//id같으면 같은 것
                return user;
        }
        
        return null;
    }
    
    User login(int id, int password){
        // ID가 등록되어 있고 비밀번호가 맞으면 회원 객체를 돌려준다.
        User user=findUser(id);
        if(user!=null && user.password==password)//비번도 같고, 존재하는 회원이라면
            return user;
        // 로그인에 실패하면 대출과 반납을 진행할 수 없다.
        System.out.println("ID 또는 비밀번호가 일치하지 않습니다.");
        return null;
    }
    
    void printUser(){// 사용자 벡터에 있는 모든 사용자를 출력
        // i에 넣을 회원을 찾기 위해 아직 정렬하지 않은 구간을 비교한다.
        for(int i=0;i<userStatus.size()-1;i++){
            // 정렬할 구간의 첫 회원을 비교 기준으로 잡는다.
            int minIndex=i;
            // 가입일이 더 빠른 회원을 찾을 때마다 위치를 기억한다.
            for(int j=i+1;j<userStatus.size();j++){
                // 같은 가입일이면 기존 후보를 바꾸지 않는다.
                if(userStatus.get(j).date<userStatus.get(minIndex).date)
                    minIndex=j;
            }
            // 선택한 회원을 i에 삽입하고 같은 가입일의 순서를 보존한다.
            if(minIndex!=i){
                User earliest=userStatus.remove(minIndex);
                // 가장 빠른 가입일의 회원을 이번에 확정할 위치로 옮긴다.
                userStatus.add(i, earliest);
            }
        }
        for(User user : userStatus)
            // 조회 화면에는 비밀번호를 출력하지 않는다.
            System.out.println("이름: "+user.name+", ID: "+user.id+", 가입일: "+user.date);
    }
}

// 콘솔 메뉴에서 입력을 받아 각 관리 객체에 전달한다.
public class Main{
    
    
    public static void main(String[] args){
        // 한 Scanner로 콘솔 입력을 읽고 각 관리 객체에 작업을 맡긴다.
        try(Scanner scanner=new Scanner(System.in)){
            BookManager manager=new BookManager();//도서관리 객체 생성
            UserManager userManager=new UserManager();//회원관리 객체 생성
            // 읽기와 쓰기에 같은 저장 파일 경로를 사용한다.
            Path dataFile=Paths.get("library-data.txt");
            
            // 첫 실행이라 파일이 없으면 빈 목록으로 시작한다.
            if(!Files.notExists(dataFile)){
                try(BufferedReader in=Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)){
                    // 한 줄씩 읽는다. 파일 끝에서는 readLine()이 null을 반환한다.
                    String line;
                    while((line=in.readLine())!=null){
                        // BOOK은 4칸, USER와 LOAN은 5칸이다.
                        boolean isBook=line.startsWith("BOOK|");
                        String[] p=line.split("\\|", isBook ? 4 : 5);
                        // 나누는 횟수를 제한해 제목이나 이름에 포함된 |도 보존한다.
                        int date=Integer.parseInt(p[1]);
                        if(isBook)
                            // 날짜, 대출 가능 권수, 제목으로 도서를 복구한다.
                            manager.bookStatus.add(new Book(date, Integer.parseInt(p[2]), p[3]));
                        else if(p[0].equals("USER"))
                            // 가입일, ID, 비밀번호, 이름으로 회원을 복구한다.
                            userManager.userStatus.add(new User(date, Integer.parseInt(p[2]),
                                    Integer.parseInt(p[3]), p[4]));
                        else if(p[0].equals("LOAN"))
                            // 재고에 대출 결과가 이미 반영되어 있으므로 기록만 넣는다.
                            manager.borrowed.add(new BorrowedBook(date, Integer.parseInt(p[2]),
                                    p[4], Integer.parseInt(p[3])));
                    }
                }
                catch(IOException | NumberFormatException | IndexOutOfBoundsException e){
                    // 불러오기에 실패하면 저장 파일을 덮어쓰지 않도록 종료한다.
                    System.out.println("불러오기 실패. "+e.getMessage());
                    return;
                }
            }
            
            // 종료 번호가 입력되거나 입력이 끝날 때까지 메뉴를 반복한다.
            while(true){
                System.out.println("\n1. 도서 등록  2. 도서 폐기  3. 보유 도서 조회  4. 회원 등록");
                // 대출·연체 조회는 8번에서 할 수 있다.
                System.out.println("5. 회원 조회  6. 대출  7. 반납  8. 대출·연체 조회  0. 종료");
                
                // 메뉴 번호에 따라 필요한 값만 받아 해당 메서드를 호출한다.
                int menu=readInt(scanner, "메뉴 번호: ", 0);
                switch(menu){
                    // 종료 번호를 받으면 main 메서드를 끝낸다.
                    case 0:
                        return;
                    case 1: {
                        // 등록일과 권수, 제목으로 Book 객체를 만든다.
                        // 날짜를 한 줄씩 입력받고 검사에 실패하면 같은 항목을 다시 받는다.
                        int date;
                        do{
                            System.out.print("등록일(YYYYMMDD): ");
                            // 기존 Scanner로 읽고, 검사 실패 시 날짜 값은 0이다.
                            date=parseDate(scanner.nextLine().trim());
                        }while(date==0);
                        int n=readInt(scanner, "권수: ", 1);
                        // 제목에 있는 띄어쓰기도 함께 받는다.
                        String title=readText(scanner, "제목: ");
                        manager.addBook(new Book(date, n, title));
                        // 등록 처리 후 다음 메뉴 입력을 받는다.
                        break;
                    }
                    case 2: {
                        // 지정한 제목의 대출 가능 재고를 폐기한다.
                        String title=readText(scanner, "제목: ");
                        int n=readInt(scanner, "폐기 권수: ", 1);
                        // 대출 중인 기록은 나중에 반납할 수 있도록 보존한다.
                        manager.deleteBook(title, n);
                        // 폐기 처리 결과가 나오면 메뉴로 돌아간다.
                        break;
                    }
                    // 보유 도서는 최초 등록일 오름차순으로 출력한다.
                    case 3:
                        manager.printBook();
                        break;
                    // 4번은 도서와 별개로 회원을 등록하는 메뉴다.
                    case 4: {
                        // Book 등록과 같이 생성자로 입력값을 초기화한다.
                        // 날짜를 한 줄씩 입력받고 검사에 실패하면 같은 항목을 다시 받는다.
                        int date;
                        do{
                            System.out.print("가입일(YYYYMMDD): ");
                            // 기존 Scanner로 읽고, 검사 실패 시 날짜 값은 0이다.
                            date=parseDate(scanner.nextLine().trim());
                        }while(date==0);
                        int id=readInt(scanner, "회원 ID: ", 1);
                        // 비밀번호와 이름도 함께 받아 회원을 등록한다.
                        int password=readInt(scanner, "비밀번호: ", 0);
                        String name=readText(scanner, "이름: ");
                        userManager.addUser(new User(date, id, password, name));
                        // 등록 성공이나 ID 중복 안내가 나온 후 메뉴로 돌아간다.
                        break;
                    }
                    // 회원 목록은 가입일 오름차순으로 출력한다.
                    case 5:
                        userManager.printUser();
                        break;
                    // 두 메뉴에 공통인 입력을 한 블록에서 처리한다.
                    case 6:
                    case 7: {
                        // 대출과 반납은 모두 회원 인증부터 진행한다.
                        int id=readInt(scanner, "회원 ID: ", 1);
                        int password=readInt(scanner, "비밀번호: ", 0);
                        // 인증에 실패했으면 다른 정보를 받기 전에 메뉴로 돌아간다.
                        User user=userManager.login(id, password);
                        if(user==null)
                            // 잘못된 인증 정보로는 재고가 바뀌지 않는다.
                            break;
                        // 대출일은 대출할 때 기록하고 반납할 때 기록을 찾는 데 사용한다.
                        String title=readText(scanner, "제목: ");
                        int n=readInt(scanner, "권수: ", 1);
                        // 반납에서는 대출 날짜가 어느 기록인지 구별해 준다.
                        // 날짜를 한 줄씩 입력받고 검사에 실패하면 같은 항목을 다시 받는다.
                        int date;
                        do{
                            System.out.print(menu==6 ? "대출일(YYYYMMDD): " : "기존 대출일(YYYYMMDD): ");
                            // 기존 Scanner로 읽고, 검사 실패 시 날짜 값은 0이다.
                            date=parseDate(scanner.nextLine().trim());
                        }while(date==0);
                        // 반납할 때는 대출일과 별도로 실제 반납일을 입력한다.
                        if(menu==6)
                            // 대출에는 이번에 받은 날짜 하나만 전달한다.
                            manager.addBorrowedBook(user, title, n, date);
                        else{
                            // 반납에는 기존 대출일과 이번 반납일이 모두 필요하다.
                            // 날짜를 한 줄씩 입력받고 검사에 실패하면 같은 항목을 다시 받는다.
                            int returnDate;
                            do{
                                System.out.print("반납일(YYYYMMDD): ");
                                // 기존 Scanner로 읽고, 검사 실패 시 날짜 값은 0이다.
                                returnDate=parseDate(scanner.nextLine().trim());
                            }while(returnDate==0);
                            // 검사를 통과한 실제 반납일을 전달한다.
                            manager.returnBook(user, title, date, n, returnDate);
                        }
                        // 대출이나 반납이 끝나면 메뉴를 다시 표시한다.
                        break;
                    }
                    // 사용자가 입력한 조회일로 미반납 도서의 연체를 판정한다.
                    case 8: {
                        // 날짜를 한 줄씩 입력받고 검사에 실패하면 같은 항목을 다시 받는다.
                        int date;
                        do{
                            System.out.print("조회일(YYYYMMDD): ");
                            // 기존 Scanner로 읽고, 검사 실패 시 날짜 값은 0이다.
                            date=parseDate(scanner.nextLine().trim());
                        }while(date==0);
                        // 조회일로 현재 미반납 기록의 연체 여부를 확인한다.
                        manager.printBorrowedBook(date);
                        break;
                    }
                    // 메뉴에 없는 번호를 입력하면 다시 메뉴를 보여 준다.
                    default:
                        System.out.println("메뉴에 있는 번호를 입력하세요.");
                }
                // 등록·폐기·대출·반납 메뉴를 처리한 뒤 세 목록을 저장한다.
                if(menu==1 || menu==2 || menu==4 || menu==6 || menu==7){
                    // UTF-8로 열고 현재 목록을 파일에 바로 덮어쓴다.
                    try(BufferedWriter out=Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)){
                        // 보유 도서 한 항목을 파일의 한 줄에 기록한다.
                        for(Book b : manager.bookStatus)
                            out.write("BOOK|"+b.date+"|"+b.n+"|"+b.title+"\n");
                        
                        // 회원 한 명을 파일의 한 줄에 기록한다.
                        for(User u : userManager.userStatus)
                            out.write("USER|"+u.date+"|"+u.id+"|"+u.password+"|"+u.name+"\n");
                        
                        // 미반납 대출 기록 한 건을 파일의 한 줄에 기록한다.
                        for(BorrowedBook loan : manager.borrowed)
                            out.write("LOAN|"+loan.date+"|"+loan.n+"|"+loan.userId+"|"+loan.title+"\n");
                    }
                    catch(IOException e){
                        // 쓰기 오류를 화면에 알린다.
                        System.out.println("저장 실패. "+e.getMessage());
                    }
                }
                
            }
        }
        catch(NoSuchElementException e){
            // 입력이 끝나면 어느 메뉴에 있든 콘솔 프로그램을 종료한다.
            System.out.println("입력이 종료되었습니다.");
        }
    }
    
    
    // main()에서 읽은 문자열을 검사한 뒤 정수 날짜로 바꾼다.
    static int parseDate(String input){
        // 빈 줄이면 다시 입력받도록 0을 돌려준다.
        if(input.isEmpty()){
            System.out.println("내용을 입력하세요.");
            return 0;
        }
        // 8자리 숫자인지 먼저 확인하면 자릿수 오류를 달력 검사 전에 걸러낼 수 있다.
        if(!input.matches("[0-9]{8}")){
            System.out.println("날짜는 20261211처럼 숫자 8자리로 입력하세요.");
            return 0;
        }
        // 숫자로 바꾼 날짜를 달력 검증에 통과한 경우에만 반환한다.
        int date=Integer.parseInt(input);
        try{
            toDate(date);
            // 검증을 마친 값은 Book이나 User에 int로 보관한다.
            return date;
        }
        catch(DateTimeException e){
            // 존재하지 않는 날짜라면 main()의 반복문에서 다시 입력받는다.
            System.out.println("달력에 존재하는 날짜를 입력하세요.");
            return 0;
        }
    }
    
    // 입력 숫자에서 자릿수별로 연·월·일을 분리한다.
    static LocalDate toDate(int date){
        
        int year=date/10000;
        int month=(date%10000)/100;
        int day=date%100;
        
        
        //아래 if문은 굳이 필요x로 보임
        if(year<1 || year>9999)
            // 0000으로 시작하는 입력은 이 프로그램의 연도 범위 밖이다.
            throw new DateTimeException("연도 범위를 벗어났습니다.");
        // 월별 일수와 윤년을 검사하며, 날짜가 불가능하면 예외가 발생한다.
        return LocalDate.of(year, month, day);
    }
    
    // 호출한 메뉴가 min으로 허용되는 최솟값을 알려 준다.
    static int readInt(Scanner scanner, String prompt, int min){
        // 정수가 아니거나 메뉴별 최소값보다 작으면 다시 입력받는다.
        while(true){
            String input=readText(scanner, prompt);
            try{
                // 정수로 변환하고 권수나 ID에 필요한 범위를 확인한다.
                int value=Integer.parseInt(input);
                if(value>=min)
                    // 범위에 맞는 값만 호출한 곳으로 전달한다.
                    return value;
            }
            catch(NumberFormatException e){
                // 변환에 실패해도 아래 안내를 출력하고 다시 받는다.
            }
            System.out.println(min+" 이상의 정수를 입력하세요.");
        }
    }
    
    static String readText(Scanner scanner, String prompt){
        // nextLine으로 읽으면 제목과 이름 중간의 공백이 유지된다.
        // 입력 안내 문구 옆에서 값을 받을 수 있도록 print를 사용한다.
        while(true){
            System.out.print(prompt);
            // 앞뒤의 공백을 제외하고 비어 있지 않은 입력을 반환한다.
            String text=scanner.nextLine().trim();
            if(!text.isEmpty())
                // 숫자 변환이 필요한 경우 호출한 메서드가 이어서 처리한다.
                return text;
            // 빈 문자열은 등록이나 검색에 넘기지 않는다.
            System.out.println("내용을 입력하세요.");
        }
    }
}



