package bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.With;

@Data
@With
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Post {

  private int id;
  private String title;
  private String body;
  private int userId;

}
